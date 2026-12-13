package jp.maruka.komachi.db.data;

import java.io.Serializable;

public abstract class EntryInfo implements Serializable {

    private static final long serialVersionUID = -8891513914408952138L;

    public static final String TABLE_NAME = "dummy";

    // カラム名
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";

    // プロパティ
    Long id = -1L;
    String name = "(no entry)";

    public EntryInfo() {
        super();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}