package com.wygplay.convertor;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import com.google.protobuf.Parser;
import com.google.protobuf.util.JsonFormat;

import java.util.Base64;
import java.util.HashSet;

public class ProtobufConvertor {
    // 预配置一个JsonFormat.Printer实例，可以复用。
    // a. preservingProtoFieldNames(): 将proto的snake_case字段名(user_id)保留，而不是转为JSON的camelCase(userId)。根据API规范选择。
    // b. includingDefaultValueFields(): 在JSON中包含值为默认值的字段（如int32的0, string的""）。根据需要选择。
    private static final JsonFormat.Printer JSON_PRINTER = JsonFormat.printer()
     .preservingProtoFieldNames()
            .includingDefaultValueFields(new HashSet<>());

    /**
     * 私有构造函数，防止该工具类被实例化。
     */
    private ProtobufConvertor() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static <T extends Message> String fromBase64ToJson(String base64Proto, Class<T> clazz)
            throws InvalidProtocolBufferException {
        try {
            // 通过反射获取 parser
            java.lang.reflect.Method parserMethod = clazz.getMethod("parser");
            @SuppressWarnings("unchecked")
            Parser<T> parser = (Parser<T>) parserMethod.invoke(null);

            byte[] protoBytes = Base64.getDecoder().decode(base64Proto);
            T message = parser.parseFrom(protoBytes);
            return JSON_PRINTER.print(message);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("无法获取 Protobuf parser", e);
        }
    }

    public static <T extends Message> String fromJsonToBase64(String json, Class<T> clazz)
            throws InvalidProtocolBufferException {
        try {
            // 通过反射获取 newBuilder
            java.lang.reflect.Method newBuilderMethod = clazz.getMethod("newBuilder");
            Message.Builder builder = (Message.Builder) newBuilderMethod.invoke(null);

            // 使用 JsonFormat.Parser 将 JSON 合并到 builder（忽略未知字段以提高兼容性）
            JsonFormat.Parser jsonParser = JsonFormat.parser().ignoringUnknownFields();
            jsonParser.merge(json, builder);

            byte[] protoBytes = builder.build().toByteArray();
            return Base64.getEncoder().encodeToString(protoBytes);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("无法获取 Protobuf builder", e);
        }
    }

}
