package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.moves.BenchedMove;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.MoveSet;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.pokemon.evolution.PreEvolution;
import com.cobblemon.mod.common.api.pokemon.moves.Learnset;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Tira dos Pokémon já capturados os golpes que só vinham da tabela antiga do Cobblemon (que dava golpes de
 * todas as gerações no nível 1, como Earthquake e Surf no Marshtomp). Roda uma vez por jogador, na primeira
 * entrada no mundo com a tabela oficial (GolpesOficiais), na equipe e no PC.
 *
 * <p>Um golpe sai quando a tabela antiga o dava até o nível atual do Pokémon e ele não pode tê-lo aprendido
 * por nível nos jogos oficiais (nem nas pré-evoluções), nem ao evoluir, nem como golpe de ovo. O jogo não
 * guarda de onde veio cada golpe, então um golpe igual aprendido por TM ou tutor também sai. Golpes ativos
 * tirados são trocados pelos golpes por nível mais recentes que o Pokémon ainda não sabe.
 */
public final class LimpezaGolpes {
    private static final Logger LOGGER = LoggerFactory.getLogger("pokeverie_ajustes");
    private static final String PERSISTED = "PlayerPersisted";
    private static final String DONE = "pokeverie_golpes_oficiais";

    private LimpezaGolpes() {
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        try {
            CompoundTag data = player.getPersistentData();
            CompoundTag persisted = data.getCompound(PERSISTED);
            if (persisted.getBoolean(DONE) || !GolpesOficiais.applied()) {
                return;
            }
            int cleaned = 0;
            for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getParty(player)) {
                cleaned += clean(pokemon) ? 1 : 0;
            }
            for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getPC(player)) {
                cleaned += clean(pokemon) ? 1 : 0;
            }
            persisted.putBoolean(DONE, true);
            data.put(PERSISTED, persisted);
            LOGGER.info("Golpes fora dos jogos oficiais tirados de {} Pokémon de um jogador", cleaned);
            if (cleaned > 0) {
                player.sendSystemMessage(Component.literal("[Pokéverie] Golpes que não existem nos jogos oficiais foram tirados de "
                    + cleaned + (cleaned == 1 ? " Pokémon seu." : " Pokémon seus.")).withStyle(ChatFormatting.YELLOW));
            }
        } catch (RuntimeException error) {
            LOGGER.warn("Não deu para limpar os golpes dos Pokémon capturados", error);
        }
    }

    private static boolean clean(Pokemon pokemon) {
        if (pokemon == null || pokemon.getForm() == null) {
            return false;
        }
        Learnset learnset = pokemon.getForm().getMoves();
        Map<String, Integer> old = learnset == null ? null : GolpesOficiais.previousLevelUpMoves(learnset);
        if (old == null) {
            return false;
        }
        int level = pokemon.getLevel();
        Set<String> legal = legalMoves(pokemon, learnset, level);
        Set<String> removed = new HashSet<>();
        for (Map.Entry<String, Integer> entry : old.entrySet()) {
            if (entry.getValue() <= level && !legal.contains(entry.getKey())) {
                removed.add(entry.getKey());
            }
        }
        if (removed.isEmpty()) {
            return false;
        }
        boolean changed = false;
        List<BenchedMove> benched = new ArrayList<>();
        for (BenchedMove move : pokemon.getBenchedMoves()) {
            if (move.getMoveTemplate() != null && removed.contains(move.getMoveTemplate().getName())) {
                benched.add(move);
            }
        }
        for (BenchedMove move : benched) {
            pokemon.getBenchedMoves().remove(move.getMoveTemplate());
            changed = true;
        }
        MoveSet moveSet = pokemon.getMoveSet();
        List<Move> active = new ArrayList<>(moveSet.getMoves());
        List<Move> kept = new ArrayList<>();
        Set<String> known = new HashSet<>();
        for (Move move : active) {
            if (!removed.contains(move.getName())) {
                kept.add(move);
                known.add(move.getName());
            }
        }
        if (kept.size() < active.size()) {
            List<MoveTemplate> newest = new ArrayList<>();
            learnset.getLevelUpMoves().forEach((moveLevel, moves) -> {
                if (moveLevel <= level) {
                    newest.addAll(moves);
                }
            });
            for (int i = newest.size() - 1; i >= 0 && kept.size() < active.size(); i--) {
                MoveTemplate template = newest.get(i);
                if (known.add(template.getName())) {
                    kept.add(template.create());
                }
            }
            if (!kept.isEmpty()) {
                moveSet.clear();
                kept.forEach(moveSet::add);
                changed = true;
            }
        }
        return changed;
    }

    private static Set<String> legalMoves(Pokemon pokemon, Learnset learnset, int level) {
        Set<String> legal = new HashSet<>();
        addLegal(legal, learnset, level);
        Species species = pokemon.getSpecies();
        for (int depth = 0; species != null && depth < 4; depth++) {
            PreEvolution pre = species.getPreEvolution();
            species = pre == null ? null : pre.getSpecies();
            if (species != null) {
                FormData form = pre.getForm();
                addLegal(legal, form != null && form.getMoves() != null ? form.getMoves() : species.getMoves(), level);
            }
        }
        return legal;
    }

    private static void addLegal(Set<String> legal, Learnset learnset, int level) {
        if (learnset == null) {
            return;
        }
        learnset.getLevelUpMovesUpTo(level).forEach(move -> legal.add(move.getName()));
        learnset.getEvolutionMoves().forEach(move -> legal.add(move.getName()));
        learnset.getEggMoves().forEach(move -> legal.add(move.getName()));
    }
}
