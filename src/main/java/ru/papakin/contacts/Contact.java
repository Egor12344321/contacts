package ru.papakin.contacts;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("contacts")
record Contact(@Id ObjectId id, String name, String email, String phone) {}
