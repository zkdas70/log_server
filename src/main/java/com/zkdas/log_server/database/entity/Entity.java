package com.zkdas.log_server.database.entity;

import java.sql.ResultSet;

public abstract class Entity {
    protected boolean _is_new;

    public Entity(ResultSet rs) {
        this._is_new = false;
    }

    public Entity() {
        this._is_new = true;
    }

    public boolean is_new() {
        return this._is_new;
    }
}
