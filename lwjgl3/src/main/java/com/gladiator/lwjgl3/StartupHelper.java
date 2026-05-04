package com.gladiator.lwjgl3;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;

/**
 * Utility to re-launch JVM with -XstartOnFirstThread on macOS.
 * On Windows/Linux — immediately returns false (no relaunch needed).
 */
public class StartupHelper {

    public static boolean startNewJvmIfRequired() {
        String osName = System.getProperty("os.name").toLowerCase();
        // Windows и Linux не требуют перезапуска
        if (!osName.contains("mac")) {
            return false;
        }
        // Проверяем флаг без LibC
        String jvmArgs = ManagementFactory.getRuntimeMXBean().getInputArguments().toString();
        if (jvmArgs.contains("-XstartOnFirstThread")) {
            return false;
        }
        // Перезапускаем JVM с нужным флагом (только macOS)
        String javaExec = System.getProperty("java.home")
                + File.separator + "bin" + File.separator + "java";
        ArrayList<String> cmd = new ArrayList<>();
        cmd.add(javaExec);
        cmd.add("-XstartOnFirstThread");
        cmd.addAll(ManagementFactory.getRuntimeMXBean().getInputArguments());
        cmd.add("-cp");
        cmd.add(System.getProperty("java.class.path"));
        cmd.add(Lwjgl3Launcher.class.getName());
        try {
            new ProcessBuilder(cmd).inheritIO().start().waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }
}
