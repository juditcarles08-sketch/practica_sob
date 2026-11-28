package service;

import authn.Credentials;
import authn.Secured;
import jakarta.ejb.Stateless;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonObject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.QueryParam;
import com.sun.xml.messaging.saaj.util.Base64;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Date;
import model.entities.Tool;
import model.entities.Customer;

@Stateless
@Path("tool")
public class ToolFacadeREST extends AbstractFacade<Tool> {

    @PersistenceContext(unitName = "Homework1PU")
    private EntityManager em;

    public ToolFacadeREST() {
        super(Tool.class);
    }
    
    // GET /rest/api/v1/tool?author=${author}&language=${language}
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getToolsOrFilters(
            @QueryParam("author") String author, 
            @QueryParam("language") String language){

        boolean teAuthor = (author != null);
        boolean teLanguage = (language != null);

        String query = "SELECT t FROM Tool t";

        if (teAuthor) {
            query += " WHERE t.autor.credentials.username = :author";
        }
        if (teLanguage) {
            if(teAuthor){
                query += " AND";
            }
            else{
                query += " WHERE";
            }
            query += " t.llenguatge = :language";
        }
        query += " ORDER BY t.nom ASC";
        
        TypedQuery<Tool> queryFinal = em.createQuery(query,Tool.class);
        
        if(teAuthor) queryFinal.setParameter("author", author);
        if(teLanguage) queryFinal.setParameter("language", language);
        
        
        List<Tool> resultat = queryFinal.getResultList();
        
        JsonArrayBuilder array = Json.createArrayBuilder();
        for (Tool t : resultat){
            JsonObjectBuilder object = Json.createObjectBuilder();
            object.add("id",t.getId());
            object.add("nom", t.getNom());
            object.add("autor", t.getAutor().getNom());
            object.add("llenguatge", t.getLlenguatge());
            
            if (!t.getIsPrivate()){ 
                if(t.getData_creacio() != null){
                    object.add("dataCreacio",t.getData_creacio().toString());
                }
                if (t.getDescripcio() != null){
                    object.add("descripcio", t.getDescripcio());
                }
                object.add("versio", t.getVersio());
                object.add("codi", t.getCodi());
                
            }
            array.add(object);
        }
        return Response.ok(array.build().toString()).build();
    }

    
    // GET /rest/api/v1/tool/{id}
    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getToolById(
            @PathParam("id") Long id,
            @HeaderParam("Authorization") String auth) {
        
        Tool t = super.find(id);
        if (t == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (t.getIsPrivate()) {
            if (auth != null&& !auth.isEmpty()) {
                String username;
                String password;
                try {
                    auth = auth.replace("Basic ", "");
                    String decode = Base64.base64Decode(auth);
                    StringTokenizer tokenizer = new StringTokenizer(decode, ":");
                    username = tokenizer.nextToken();
                    password = tokenizer.nextToken();
                } catch (@SuppressWarnings("unused") Exception e) {
                    return Response.status(Response.Status.BAD_REQUEST).build();
                }

                try {
                    TypedQuery<Credentials> query = em.createNamedQuery("Credentials.findUser", Credentials.class);
                    Credentials c = query.setParameter("username", username)
                            .getSingleResult();
                    if (!c.getPassword().equals(password)) {
                        return Response.status(Response.Status.FORBIDDEN).build();
                    }
                } catch (@SuppressWarnings("unused") NoResultException e) {
                    return Response.status(Response.Status.UNAUTHORIZED).build();
                }
            } else {
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }
        }

        JsonObjectBuilder object = Json.createObjectBuilder();
        object.add("id", t.getId());
        object.add("nom", t.getNom());
        object.add("autor", t.getAutor().getNom());
        object.add("llenguatge", t.getLlenguatge());
        object.add("isPrivate", t.getIsPrivate());

        if (t.getData_creacio() != null) {
            object.add("dataCreacio", t.getData_creacio().toString());
        }
        if (t.getDescripcio() != null) {
            object.add("descripcio", t.getDescripcio());
        }
        if (t.getVersio() != null) {
            object.add("versio", t.getVersio());
        }
        if (t.getCodi() != null) {
            object.add("codi", t.getCodi());
        }

        return Response.ok(object.build().toString()).build();
    }
    
    // POST /rest/api/v1/tool
    @POST
    @Secured
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    public Response createTool(Tool entity) {
        if (entity == null
                || entity.getNom() == null
                || entity.getLlenguatge() == null
                || entity.getCodi() == null
                || entity.getAutor() == null
                || entity.getAutor().getId() == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        Customer autor = em.find(Customer.class, entity.getAutor().getId());
        if (autor == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        entity.setAutor(autor);

        super.create(entity);

        JsonObjectBuilder object = Json.createObjectBuilder();
        object.add("id", entity.getId());

        return Response.status(Response.Status.CREATED).entity(object.build().toString()).build();
    }
    
    @Override
    protected EntityManager getEntityManager() {
        return em;
    }
}