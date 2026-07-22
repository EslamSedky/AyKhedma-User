package com.aykhedma.helper;

import com.aykhedma.api.API;

import io.realm.DynamicRealm;
import io.realm.FieldAttribute;
import io.realm.Realm;
import io.realm.RealmMigration;
import io.realm.RealmSchema;

public class DBMigration implements RealmMigration {

    @Override
    public void migrate(DynamicRealm realm, long oldVersion, long newVersion) {

        // DynamicRealm exposes an editable schema
        RealmSchema schema = realm.getSchema();

        // Migrate to version 1: Add a new attribute.
        if (oldVersion == 0) {
            schema.get("Product")
                    .addField("stock", int.class);
            schema.get("Store")
                    .addField("stockEnabled", int.class);
            oldVersion++;
        }
    }

    @Override
    public int hashCode() {
        return API.DB_VERSION;
    }

    @Override
    public boolean equals(Object o) {
        return (o instanceof DBMigration);
    }
}