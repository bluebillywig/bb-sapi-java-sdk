package com.bluebillywig.sapi.entities;

import com.bluebillywig.sapi.Entity;
import com.bluebillywig.sapi.RequestOptions;
import com.bluebillywig.sapi.SapiResponse;
import com.bluebillywig.sapi.Sdk;
import com.bluebillywig.sapi.contracts.Creatable;
import com.bluebillywig.sapi.contracts.Deletable;
import com.bluebillywig.sapi.contracts.Gettable;
import com.bluebillywig.sapi.contracts.Listable;
import com.bluebillywig.sapi.contracts.Updatable;
import com.bluebillywig.sapi.types.PlaylistProps;
import com.bluebillywig.sapi.util.QueryParams;
import com.bluebillywig.sapi.util.SapiJson;
import com.fasterxml.jackson.databind.node.ObjectNode;

/** CRUD operations on {@code /sapi/playlist}. */
public final class Playlist extends Entity
        implements Listable, Gettable, Creatable<PlaylistProps>, Updatable<PlaylistProps>, Deletable {
    private static final String PATH = "/sapi/playlist";

    /**
     * Creates the entity.
     *
     * @param sdk the SDK
     */
    public Playlist(Sdk sdk) {
        super(sdk);
    }

    @Override
    public SapiResponse list(int limit, int offset, String sort) {
        return getSdk().sendRequest("GET", PATH, new RequestOptions().setQuery(QueryParams.build(
                QueryParams.param("limit", limit),
                QueryParams.param("offset", offset),
                QueryParams.param("sort", sort))));
    }

    @Override
    public SapiResponse get(String id) {
        return getSdk().sendRequest("GET", PATH + "/" + QueryParams.encode(id));
    }

    @Override
    public SapiResponse create(PlaylistProps props) {
        return getSdk().sendRequest("PUT", PATH, new RequestOptions().setJson(props));
    }

    /**
     * Updates a playlist. SAPI does not keep every field that is left out: send at least
     * {@code listtype}, {@code status}, {@code cat} and the contents ({@code items} or the query)
     * with every update (see the README).
     *
     * @param id the playlist ID; also sent in the body, over an {@code id} in the properties
     * @param props the properties to update; not changed
     * @return the response
     */
    @Override
    public SapiResponse update(String id, PlaylistProps props) {
        ObjectNode body = SapiJson.mapper().createObjectNode();
        if (props != null) {
            body.setAll((ObjectNode) SapiJson.mapper().valueToTree(props));
        }
        // SAPI creates a new playlist when the body has no id, whatever the URL says.
        body.put("id", id);
        return getSdk().sendRequest("PUT", PATH + "/" + QueryParams.encode(id), new RequestOptions().setJson(body));
    }

    @Override
    public SapiResponse delete(String id) {
        return getSdk().sendRequest("DELETE", PATH + "/" + QueryParams.encode(id));
    }
}
