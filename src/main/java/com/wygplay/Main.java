package com.wygplay;

import com.google.protobuf.InvalidProtocolBufferException;
import com.wygplay.convertor.ProtobufConvertor;
import com.wygplay.proto.UserProto;
import sun.rmi.server.UnicastServerRef;

public class Main {

    public static void main(String[] args) throws InvalidProtocolBufferException {
        UserProto.UserProfile user = UserProto.UserProfile.newBuilder()
                .setUserId(123)
                .setName("Alice")
                .setEmail("123@qq.com")
                .build();
        byte[] bytes = user.toByteArray();
        String base64 = java.util.Base64.getEncoder().encodeToString(bytes);
        System.out.println(base64);
        System.out.println(ProtobufConvertor.fromBase64ToJson(base64, UserProto.UserProfile.class));
        System.out.println(ProtobufConvertor.fromJsonToBase64("{\"user_id\":123,\"name\":\"Alice\",\"email\":\"123@qq.com\"}", UserProto.UserProfile.class));
    }
}