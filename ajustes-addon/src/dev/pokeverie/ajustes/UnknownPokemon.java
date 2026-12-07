package dev.pokeverie.ajustes;

import com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;

/**
 * Pokémon que o jogador ainda não conhece: espécie sem registro na Pokédex (o Cobblemon registra a
 * espécie ao vê-la numa batalha). O nome fica "???" e o sprite do Pokénav fica preto, como no Jade
 * e na placa de nome do Cobblemon (displayNameForUnknownPokemon desligado). Só no cliente.
 */
public final class UnknownPokemon {
    public static final String HIDDEN = "???";

    private UnknownPokemon() {
    }

    public static boolean unknown(Species species) {
        try {
            return species != null && CobblemonClient.INSTANCE.getClientPokedexData()
                .getKnowledgeForSpecies(species.getResourceIdentifier()) == PokedexEntryProgress.UNREGISTERED;
        } catch (RuntimeException | LinkageError error) {
            return false;
        }
    }

    public static boolean unknown(Entity entity) {
        if (!(entity instanceof PokemonEntity pokemonEntity)) {
            return false;
        }
        Pokemon pokemon = pokemonEntity.getPokemon();
        return pokemon != null && unknown(pokemon.getSpecies());
    }

    /** O nome da espécie, ou "???" se o jogador não a conhece. */
    public static MutableComponent name(Species species) {
        return unknown(species) ? Component.literal(HIDDEN) : species.getTranslatedName();
    }
}
