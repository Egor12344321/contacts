package ru.papakin.contacts;

import jakarta.validation.Valid;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/contacts")
public class ContactsController {
    private final MongoTemplate mongo;

    public ContactsController(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @GetMapping
    public List<ContactResponse> list() {
        Query query = new Query().with(Sort.by("id"));
        return mongo.find(query, Contact.class).stream()
                .map(ContactResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public ContactResponse read(@PathVariable String id) {
        Contact contact = mongo.findOne(byId(id), Contact.class);
        return ContactResponse.from(requireContact(contact));
    }

    @PostMapping
    public ResponseEntity<ContactResponse> create(
            @Valid @RequestBody ContactInput input
    ) {
        Contact contact = new Contact(new ObjectId(), input.name(),
                input.email(), input.phone());
        ContactResponse created = ContactResponse.from(mongo.insert(contact));
        return ResponseEntity.created(URI.create("/api/contacts/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ContactResponse update(@PathVariable String id,
                                  @Valid @RequestBody ContactInput input) {
        Update update = new Update().set("name", input.name())
                .set("email", input.email())
                .set("phone", input.phone());
        Contact contact = mongo.findAndModify(byId(id), update,
                FindAndModifyOptions.options().returnNew(true), Contact.class);
        return ContactResponse.from(requireContact(contact));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (mongo.remove(byId(id), Contact.class).getDeletedCount() == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Контакт не найден");
        }
        return ResponseEntity.noContent().build();
    }

    private static Query byId(String id) {
        if (!ObjectId.isValid(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Некорректный идентификатор");
        }
        return Query.query(Criteria.where("id").is(new ObjectId(id)));
    }

    private static Contact requireContact(Contact contact) {
        if (contact == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Контакт не найден");
        }
        return contact;
    }
}
