package ru.papakin.contacts;

record ContactResponse(String id, String name, String email, String phone) {
    static ContactResponse from(Contact contact) {
        return new ContactResponse(contact.id().toHexString(),
                contact.name(), contact.email(), contact.phone());
    }
}
