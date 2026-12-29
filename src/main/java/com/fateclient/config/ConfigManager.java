package com.fateclient.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.fateclient.ClientMod;
import com.fateclient.module.Module;
import com.fateclient.module.Setting;
import net.minecraft.client.Minecraft;

import java.io.*;

/** JSON em config/fateclient/. "config" e o atual; "perfil1..3" sao os perfis. */
public class ConfigManager {
    private static File file(String name) {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config/fateclient");
        dir.mkdirs();
        return new File(dir, name + ".json");
    }

    public static boolean exists(String name) { return file(name).exists(); }

    public static void save() { save("config"); }

    public static void save(String name) {
        JsonObject root = new JsonObject();
        for (Module module : ClientMod.ALL) {
            JsonObject json = new JsonObject();
            json.addProperty("enabled", module.isEnabled());
            for (Setting s : module.settings) {
                json.add(s.name, s.type == Setting.Type.TEXT ? new JsonPrimitive(s.str()) : new JsonPrimitive(s.get()));
            }
            root.add(module.name, json);
        }
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file(name)), "UTF-8")) {
            writer.write(new GsonBuilder().setPrettyPrinting().create().toJson(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load(String name) {
        if (!exists(name)) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(file(name)), "UTF-8")) {
            JsonObject root = new JsonParser().parse(reader).getAsJsonObject();
            for (Module module : ClientMod.ALL) {
                if (!root.has(module.name)) continue;
                JsonObject json = root.getAsJsonObject(module.name);
                if (json.has("enabled")) module.restoreEnabled(json.get("enabled").getAsBoolean());
                for (Setting s : module.settings) {
                    if (!json.has(s.name)) continue;
                    if (s.type == Setting.Type.TEXT) s.setText(json.get(s.name).getAsString());
                    else s.set(json.get(s.name).getAsDouble());
                    module.changed(s);
                }
            }
        } catch (Exception e) {
            // Config corrompido nao deve impedir o jogo de abrir
            e.printStackTrace();
        }
    }
}
