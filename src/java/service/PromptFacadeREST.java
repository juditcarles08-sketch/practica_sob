package service;

import authn.Credentials;
import authn.Secured;
import jakarta.ejb.Stateless;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import model.entities.Customer;
import model.entities.Etiqueta;
import model.entities.Prompt;
import model.entities.Tool;

@Stateless
@Path("prompt")
public class PromptFacadeREST extends AbstractFacade<Prompt> {

    @PersistenceContext(unitName = "Homework1PU")
    private EntityManager em;

    public PromptFacadeREST() {
        super(Prompt.class);
    }

    // GET /rest/api/v1/prompt?author=${author}&tag=${tag}
    //    Llista tots els prompts disponibles, ordenats per títol. Es poden afegir els següents filtres opcionals:
    //        author=${author} per mostrar només els prompts creats per un determinat usuari.
    //        tag=${tag} per mostrar només els prompts etiquetats amb una determinada categoria.
    //    El filtratge s'ha de realitzar mitjançant una consulta a la base de dades. No s'acceptarà com a vàlid retornar tots els prompts i filtrar-los programàticament amb Java.
    //    Si el prompt és públic, es retornarà la informació completa. Si és privat, només l'identificador, el títol, l'autor i la data de creació.
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllPrompts(@QueryParam("tag") String tag, @Context HttpHeaders headers) {
        boolean authenticated = getAuthenticatedCustomer(headers) != null;

        TypedQuery<Prompt> query;
        if (tag != null && !tag.isBlank()) {
            query = em.createQuery(
                "SELECT DISTINCT p FROM Prompt p JOIN p.etiquetes e WHERE LOWER(e.name) = LOWER(:tag) ORDER BY p.titol ASC",
                Prompt.class
            );
            query.setParameter("tag", tag.trim());
        } else {
            query = em.createQuery(
                "SELECT p FROM Prompt p ORDER BY p.titol ASC",
                Prompt.class
            );
        }

        List<Prompt> prompts = query.getResultList();
        JsonArrayBuilder arrayBuilder = Json.createArrayBuilder();

        for (Prompt prompt : prompts) {
            if (Boolean.TRUE.equals(prompt.getIsPrivate()) && !authenticated) {
                arrayBuilder.add(buildRestrictedPromptJson(prompt));
            } else {
                arrayBuilder.add(buildFullPromptJson(prompt, authenticated));
            }
        }

        return Response.ok(arrayBuilder.build()).build();
    }
    
    // GET /rest/api/v1/prompt/{id}
    //    Retorna tota la informació corresponent al prompt identificat per {id}.
    //    Si el prompt no existeix, cal retornar el codi HTTP corresponent.
    //    Si el prompt és privat, només es podrà retornar si l'usuari està registrat (autentificat).
   @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPromptById(@PathParam("id") Long id, @Context HttpHeaders headers) {
        Prompt prompt = super.find(id);
        if (prompt == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Json.createObjectBuilder().add("error", "Prompt no trobat").build())
                    .build();
        }

        boolean authenticated = getAuthenticatedCustomer(headers) != null;
        if (Boolean.TRUE.equals(prompt.getIsPrivate()) && !authenticated) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Json.createObjectBuilder().add("error", "Autenticació requerida per accedir a aquest prompt privat").build())
                    .build();
        }

        return Response.ok(buildFullPromptJson(prompt, authenticated)).build();
    }
    
    
    // POST /rest/api/v1/prompt
    //    Registra un nou prompt a partir d'un document JSON proporcionat pel client.
    //    S'haurà de validar com a mínim:
    //      que el títol no sigui buit;
    //      que el contingut del prompt existeixi;
    //    que l'autor existeixi al sistema;
    //    que les eines associades al prompt existeixin.
    //    En cas correcte, es retornarà HTTP 201 Created amb l'identificador del nou prompt.
    //    Per aquesta operació cal que l'usuari estigui autentificat.
    @POST
    @Secured
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createPrompt(JsonObject body, @Context HttpHeaders headers, @Context UriInfo uriInfo) {
        Customer autor = getAuthenticatedCustomer(headers);
        if (autor == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Json.createObjectBuilder().add("error", "Usuari no identificat").build())
                    .build();
        }

        String titol = getStringField(body, "titol", "title");
        String plantilla = getStringField(body, "plantilla", "template");

        if (titol == null || titol.isBlank() || plantilla == null || plantilla.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Json.createObjectBuilder().add("error", "Els camps 'titol' (o 'title') i 'plantilla' (o 'template') són obligatoris").build())
                    .build();
        }

        Prompt prompt = new Prompt();
        prompt.setTitol(titol);
        prompt.setPlantilla(plantilla);
        prompt.setAutor(autor);
        prompt.setData_creacio(new Date());

        String descripcio = getStringField(body, "descripcio", "description");
        if (descripcio != null) {
            prompt.setDescripcio(descripcio);
        }

        if (body.containsKey("isPrivate") && !body.isNull("isPrivate")) {
            prompt.setIsPrivate(body.getBoolean("isPrivate"));
        } else {
            prompt.setIsPrivate(false);
        }

        JsonArray tagsArray = getArrayField(body, "etiquetes", "tags");
        if (tagsArray != null) {
            prompt.setEtiquetes(resolveOrCreateEtiquetes(tagsArray));
        }

        JsonArray toolsArray = getArrayField(body, "eines", "toolIds");
        if (toolsArray != null) {
            prompt.setEina(resolveToolsFromIds(toolsArray));
        }

        super.create(prompt);
        em.flush();

        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(prompt.getId())).build();
        return Response.created(location).entity(buildFullPromptJson(prompt, true)).build();
    }
    
    
    // GET /rest/api/v1/prompt/{id}/tools
    //    Retorna la llista d'eines associades al prompt identificat per {id}.
    //    Si el prompt no existeix, o no hi ha eines associades cal retornar el codi HTTP corresponent.
    //    Si el prompt és privat, només es podrà retornar si l'usuari està registrat (autentificat).
    @GET
    @Path("{id}/tools")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPromptTools(@PathParam("id") Long id, @Context HttpHeaders headers) {
        Prompt prompt = super.find(id);
        if (prompt == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Json.createObjectBuilder().add("error", "Prompt no trobat").build())
                    .build();
        }

        boolean authenticated = getAuthenticatedCustomer(headers) != null;
        if (Boolean.TRUE.equals(prompt.getIsPrivate()) && !authenticated) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Json.createObjectBuilder().add("error", "Autenticació requerida per veure les eines d'un prompt privat").build())
                    .build();
        }

        JsonArrayBuilder toolsArray = Json.createArrayBuilder();
        if (prompt.getEina() != null) {
            for (Tool tool : prompt.getEina()) {
                if (Boolean.TRUE.equals(tool.getIsPrivate()) && !authenticated) {
                    toolsArray.add(buildRestrictedToolSummary(tool));
                } else {
                    toolsArray.add(buildFullToolSummary(tool));
                }
            }
        }

        return Response.ok(toolsArray.build()).build();
    }
    

    //PUT /rest/api/v1/prompt/{id}/tools
    //    Actualitza les eines associades al prompt identificat per {id}. El client enviarà una llista amb els identificadors de les eines que vulgui associar al prompt.
    //    Per aquesta operació cal que l'usuari estigui autentificat.
    @PUT
    @Path("{id}/tools")
    @Secured
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updatePromptTools(@PathParam("id") Long id, JsonValue body, @Context HttpHeaders headers) {
        Prompt prompt = super.find(id);
        if (prompt == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Json.createObjectBuilder().add("error", "Prompt no trobat").build())
                    .build();
        }

        Customer currentUser = getAuthenticatedCustomer(headers);
        if (currentUser == null || !prompt.getAutor().getId().equals(currentUser.getId())) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Json.createObjectBuilder().add("error", "Només l'autor pot modificar les eines d'aquest prompt").build())
                    .build();
        }

        JsonArray idsArray = null;
        if (body.getValueType() == JsonValue.ValueType.ARRAY) {
            idsArray = body.asJsonArray();
        } else if (body.getValueType() == JsonValue.ValueType.OBJECT) {
            JsonObject obj = body.asJsonObject();
            idsArray = getArrayField(obj, "eines", "toolIds");
        }

        if (idsArray == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Json.createObjectBuilder().add("error", "Cal enviar una llista d'IDs d'eines (ex: [1, 2] o {\"toolIds\": [1, 2]})").build())
                    .build();
        }

        List<Tool> updatedTools = resolveToolsFromIds(idsArray);
        prompt.setEina(updatedTools);
        super.edit(prompt);

        return Response.ok(buildFullPromptJson(prompt, true)).build();
    }
    

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }
    
    
    // --- MÉTODOS AUXILIARES ---

    // Busca cada Etiqueta en BD por nombre; si no existe, la crea y la persiste
    private List<Etiqueta> resolveOrCreateEtiquetes(JsonArray tagsArray) {
        List<Etiqueta> result = new ArrayList<>();
        for (JsonValue val : tagsArray) {
            if (val.getValueType() == JsonValue.ValueType.STRING) {
                String tagName = ((JsonString) val).getString().trim();
                if (tagName.isEmpty()) continue;

                Etiqueta etiqueta;
                try {
                    TypedQuery<Etiqueta> q = em.createQuery(
                        "SELECT e FROM Etiqueta e WHERE LOWER(e.name) = LOWER(:name)",
                        Etiqueta.class
                    );
                    q.setParameter("name", tagName);
                    etiqueta = q.getSingleResult();
                } catch (NoResultException ex) {
                    etiqueta = new Etiqueta();
                    etiqueta.setName(tagName);
                    em.persist(etiqueta);
                }

                if (!result.contains(etiqueta)) {
                    result.add(etiqueta);
                }
            }
        }
        return result;
    }

    private List<Tool> resolveToolsFromIds(JsonArray idsArray) {
        List<Tool> tools = new ArrayList<>();
        for (JsonValue val : idsArray) {
            if (val.getValueType() == JsonValue.ValueType.NUMBER) {
                Long toolId = ((JsonNumber) val).longValue();
                Tool tool = em.find(Tool.class, toolId);
                if (tool != null && !tools.contains(tool)) {
                    tools.add(tool);
                }
            }
        }
        return tools;
    }

    private JsonObject buildAuthorJson(Customer autor) {
        String username = (autor.getCredentials() != null) ? autor.getCredentials().getUsername() : "";
        return Json.createObjectBuilder()
                .add("id", autor.getId())
                .add("username", username)
                .add("nom", autor.getNom() != null ? autor.getNom() : "")
                .build();
    }

    // Devuelve solo los 4 campos básicos cuando el prompt es privado y el usuario es anónimo
    private JsonObject buildRestrictedPromptJson(Prompt prompt) {
        return Json.createObjectBuilder()
                .add("id", prompt.getId())
                .add("titol", prompt.getTitol())
                .add("autor", buildAuthorJson(prompt.getAutor()))
                .add("data_creacio", prompt.getData_creacio() != null ? prompt.getData_creacio().toString() : "")
                .build();
    }

    // Devuelve toda la información del prompt
    private JsonObject buildFullPromptJson(Prompt prompt, boolean authenticated) {
        JsonArrayBuilder tagsBuilder = Json.createArrayBuilder();
        if (prompt.getEtiquetes() != null) {
            for (Etiqueta et : prompt.getEtiquetes()) {
                tagsBuilder.add(et.getName());
            }
        }

        JsonArrayBuilder toolsBuilder = Json.createArrayBuilder();
        if (prompt.getEina() != null) {
            for (Tool tool : prompt.getEina()) {
                if (Boolean.TRUE.equals(tool.getIsPrivate()) && !authenticated) {
                    toolsBuilder.add(buildRestrictedToolSummary(tool));
                } else {
                    toolsBuilder.add(buildFullToolSummary(tool));
                }
            }
        }

        return Json.createObjectBuilder()
                .add("id", prompt.getId())
                .add("titol", prompt.getTitol())
                .add("descripcio", prompt.getDescripcio() != null ? prompt.getDescripcio() : "")
                .add("plantilla", prompt.getPlantilla())
                .add("autor", buildAuthorJson(prompt.getAutor()))
                .add("etiquetes", tagsBuilder)
                .add("data_creacio", prompt.getData_creacio() != null ? prompt.getData_creacio().toString() : "")
                .add("isPrivate", Boolean.TRUE.equals(prompt.getIsPrivate()))
                .add("eina", toolsBuilder)
                .build();
    }

    private JsonObject buildRestrictedToolSummary(Tool tool) {
        return Json.createObjectBuilder()
                .add("id", tool.getId())
                .add("nom", tool.getNom())
                .add("autor", buildAuthorJson(tool.getAutor()))
                .add("llenguatge", tool.getLlenguatge() != null ? tool.getLlenguatge() : "")
                .build();
    }

    private JsonObject buildFullToolSummary(Tool tool) {
        return Json.createObjectBuilder()
                .add("id", tool.getId())
                .add("nom", tool.getNom())
                .add("descripcio", tool.getDescripcio() != null ? tool.getDescripcio() : "")
                .add("llenguatge", tool.getLlenguatge() != null ? tool.getLlenguatge() : "")
                .add("codi", tool.getCodi())
                .add("isPrivate", Boolean.TRUE.equals(tool.getIsPrivate()))
                .build();
    }

    // Permite leer claves en catalán o en inglés en el JSON de entrada
    private String getStringField(JsonObject obj, String primaryKey, String fallbackKey) {
        if (obj.containsKey(primaryKey) && !obj.isNull(primaryKey)) {
            return obj.getString(primaryKey);
        }
        if (obj.containsKey(fallbackKey) && !obj.isNull(fallbackKey)) {
            return obj.getString(fallbackKey);
        }
        return null;
    }

    private JsonArray getArrayField(JsonObject obj, String primaryKey, String fallbackKey) {
        if (obj.containsKey(primaryKey) && !obj.isNull(primaryKey)) {
            return obj.getJsonArray(primaryKey);
        }
        if (obj.containsKey(fallbackKey) && !obj.isNull(fallbackKey)) {
            return obj.getJsonArray(fallbackKey);
        }
        return null;
    }

    // Valida Basic Auth en Credentials y busca el Customer vinculado por @OneToOne
    private Customer getAuthenticatedCustomer(HttpHeaders headers) {
        List<String> authHeaders = headers.getRequestHeader(HttpHeaders.AUTHORIZATION);
        if (authHeaders == null || authHeaders.isEmpty()) {
            return null;
        }

        String authHeader = authHeaders.get(0);
        if (!authHeader.startsWith("Basic ")) {
            return null;
        }

        try {
            String base64 = authHeader.substring("Basic ".length()).trim();
            String decoded = new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
            String[] parts = decoded.split(":", 2);
            if (parts.length != 2) {
                return null;
            }

            TypedQuery<Credentials> credQuery = em.createNamedQuery("Credentials.findUser", Credentials.class);
            credQuery.setParameter("username", parts[0]);
            Credentials creds = credQuery.getSingleResult();

            if (!creds.getPassword().equals(parts[1])) {
                return null;
            }

            TypedQuery<Customer> custQuery = em.createQuery(
                "SELECT c FROM Customer c WHERE c.credentials.id = :credId",
                Customer.class
            );
            custQuery.setParameter("credId", creds.getId());
            return custQuery.getSingleResult();
        } catch (NoResultException | IllegalArgumentException e) {
            return null;
        }
    }
}