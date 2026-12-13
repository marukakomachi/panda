# Keep inner class attributes so Java Serialization recognizes nested classes (e.g., Apa9Info$InningScore)
-keepattributes InnerClasses,EnclosingMethod,Signature

# Preserve PANDA Serializable models persisted as SQLite BLOBs (SqlHelper)
# and passed via Intent/Bundle extras, including explicit serialVersionUID
# and all serialized instance fields (including synthetic outer references).
-keep class jp.maruka.komachi.db.data.** implements java.io.Serializable {
    static final long serialVersionUID;
    *;
}
-keep class jp.maruka.komachi.game.data.** implements java.io.Serializable {
    static final long serialVersionUID;
    *;
}
