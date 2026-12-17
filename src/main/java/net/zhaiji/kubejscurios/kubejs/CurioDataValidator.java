package net.zhaiji.kubejscurios.kubejs;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import java.util.regex.Pattern;

public final class CurioDataValidator {
    private static final Pattern NAME = Pattern.compile("[a-z0-9_.-]+");

    private CurioDataValidator() {
    }

    static void checkSize(int size) {
        if (size < 0) {
            throw new IllegalArgumentException("参数'size'不能为负数：" + size);
        }
    }

    static void appendUnique(JsonObject data, String key, String value) {
        JsonArray values = data.getAsJsonArray(key);
        if (values == null) {
            values = new JsonArray();
            data.add(key, values);
        }
        JsonPrimitive element = new JsonPrimitive(value);
        if (!values.contains(element)) {
            values.add(element);
        }
    }

    public static JsonObject validateSlot(String slot, JsonObject options) {
        checkName("槽位", slot);
        JsonObject json = options == null ? new JsonObject() : options;

        if (json.has("size")) {
            checkSize(GsonHelper.getAsInt(json, "size"));
        }
        if (json.has("icon")) {
            checkId("icon", GsonHelper.getAsString(json, "icon"));
        }
        if (json.has("validators")) {
            for (JsonElement element : GsonHelper.getAsJsonArray(json, "validators")) {
                checkId("validators", element.getAsString());
            }
        }

        return json;
    }

    public static JsonObject validateEntity(String fileName, JsonObject options) {
        checkName("实体分配", fileName);
        JsonObject json = options == null ? new JsonObject() : options;

        if (json.has("entities")) {
            for (JsonElement element : GsonHelper.getAsJsonArray(json, "entities")) {
                String entity = element.getAsString();
                if (entity.startsWith("#")) {
                    throw new IllegalArgumentException("Curios 5.x的实体分配无法解析实体类型标签：" + entity);
                }
                checkId("entities", entity);
            }
        }
        if (json.has("slots")) {
            for (JsonElement element : GsonHelper.getAsJsonArray(json, "slots")) {
                checkName("槽位", element.getAsString());
            }
        }

        return json;
    }

    /** 槽位标识符与数据文件名只能是单段小写名称，禁止路径穿越、下划线开头（Curios会忽略）与.json后缀。 */
    public static void checkName(String kind, String value) {
        if (value == null || value.equals(".") || value.equals("..") || !NAME.matcher(value).matches()
            || value.startsWith("_") || value.endsWith(".json")) {
            throw new IllegalArgumentException(kind + "标识符不合法：" + value);
        }
    }

    private static void checkId(String key, String value) {
        if (ResourceLocation.tryParse(value) == null) {
            throw new IllegalArgumentException("参数'" + key + "'不是合法的标识符：" + value);
        }
    }
}
