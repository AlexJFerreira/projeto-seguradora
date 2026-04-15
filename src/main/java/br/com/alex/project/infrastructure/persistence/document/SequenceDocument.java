package br.com.alex.project.infrastructure.persistence.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "counters")
public class SequenceDocument {

    @Id
    private String id;
    private long seq;

    public String getId() { return id; }
    public long getSeq() { return seq; }

}
