package com.mojang.blaze3d.platform;

import java.io.IOException;
import java.io.InputStream;

/** Só para compilar: assinatura do NativeImage do cliente 1.21.1. */
public final class NativeImage implements AutoCloseable {
    public static NativeImage read(InputStream input) throws IOException {
        return null;
    }

    public int getWidth() {
        return 0;
    }

    public int getHeight() {
        return 0;
    }

    public int getPixelRGBA(int x, int y) {
        return 0;
    }

    @Override
    public void close() {
    }
}
