package io.github.freehij.util;

import com.mojang.blaze3d.Blaze3D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Util;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Path;

public class Compat {
    public static void setScreen(Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        Method old = find(Minecraft.class, "setScreen", Screen.class);
        if (old != null) invoke(old, mc, screen);
        else mc.gui.setScreen(screen);
    }

    public static void open(Path path) {
        Method current = find(Blaze3D.class, "openPath", Path.class);
        if (current != null) {
            invoke(current, null, path);
            return;
        }
        Method platform = find(Util.class, "getPlatform");
        invoke(find(platform.getReturnType(), "openFile", File.class), invoke(platform, null), path.toFile());
    }

    static Method find(Class<?> owner, String name, Class<?>... types) {
        try {
            return owner.getMethod(name, types);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    static Object invoke(Method method, Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
