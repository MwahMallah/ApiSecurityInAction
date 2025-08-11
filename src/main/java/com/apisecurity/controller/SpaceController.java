package com.apisecurity.controller;

import org.dalesbred.Database;
import org.json.JSONObject;
import spark.Request;
import spark.Response;

public class SpaceController {
    private final Database database;

    public SpaceController(Database database) {
        this.database = database;
    }

    public JSONObject createSpace(Request request, Response response) {
        var reqJson = new JSONObject(request.body());
        var spaceName = reqJson.get("name");
        var owner = reqJson.get("owner");

        return database.withTransaction(tx -> {
            var spaceId = database.findUniqueLong("SELECT NEXT VALUE FOR space_id_seq");
            // WARNING: this next line of code contains a
            // security vulnerability!
            database.updateUnique("INSERT INTO spaces(space_id, name, owner) " +
                    "VALUES(" + spaceId + ", '" + spaceName + "', '" + owner + "');");

            response.status(201);
            response.header("Location", "/spaces/" + spaceId);

            return new JSONObject()
                .put("name", spaceName)
                .put("owner", owner);
        });
    }
}
