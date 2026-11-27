package service;

import jakarta.ejb.Stateless;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.GET;
//import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
//import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import model.entities.Customer;
import model.entities.Prompt;
import model.entities.Tool;
//import authn.Secured;

@Stateless
@Path("customer")
public class CustomerFacadeREST extends AbstractFacade<Customer> {

    @PersistenceContext(unitName = "Homework1PU")
    private EntityManager em;

    public CustomerFacadeREST() {
        super(Customer.class);
    }

    // GET /rest/api/v1/customer
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllCustomers() {
        List<Customer> customers = super.findAll();
        JsonArrayBuilder arrayBuilder = Json.createArrayBuilder();

        for (Customer c : customers) {
            JsonObjectBuilder obj = Json.createObjectBuilder()
                    .add("id", c.getId())
                    .add("nom", c.getNom())
                    .add("username", c.getCredentials().getUsername());
            arrayBuilder.add(obj);
        }

        return Response.ok(arrayBuilder.build().toString()).build();
    }

    // GET /rest/api/v1/customer/{id}
    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getCustomerById(@PathParam("id") Long id) {
        Customer c = super.find(id);
        if (c == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Buscar último prompt del cliente (ordenado por fecha descendente)
        List<Prompt> prompts = em.createQuery(
                "SELECT p FROM Prompt p WHERE p.autor.id = :id ORDER BY p.data_creacio DESC", Prompt.class)
                .setParameter("id", id)
                .setMaxResults(1)
                .getResultList();

        // Buscar última tool del cliente (ordenado por fecha descendente)
        List<Tool> tools = em.createQuery(
                "SELECT t FROM Tool t WHERE t.autor.id = :id ORDER BY t.data_creacio DESC", Tool.class)
                .setParameter("id", id)
                .setMaxResults(1)
                .getResultList();

        
        JsonObjectBuilder links = Json.createObjectBuilder();
        JsonObjectBuilder linkPrompt = Json.createObjectBuilder();
        JsonObjectBuilder linkTool = Json.createObjectBuilder();
        if (!prompts.isEmpty()) {

            linkPrompt.add("href", "/prompt/" + prompts.get(0).getId());
            links.add("last-prompt-added", linkPrompt);
        }
        if (!tools.isEmpty()) {
            linkTool.add("href", "/tool/" + tools.get(0).getId());
            links.add("last-tool-added", linkTool);
        }
    
        JsonObjectBuilder json = Json.createObjectBuilder()
                .add("id", c.getId())
                .add("nom", c.getNom())
                .add("username", c.getCredentials().getUsername())
                .add("_links", links);

        return Response.ok(json.build().toString()).build();
    }
    
//    // PUT /rest/api/v1/customer/{id}
//    @PUT
//    @Secured
//    @Path("{id}")
//    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
//    public void edit(@PathParam("id") Long id, Customer entity) {
//        Customer c = super.find(id);
//        if (c != null && entity != null){
//            if (entity.getNom() != null) {
//                c.setNom(entity.getNom());
//            }
//            if (entity.getNom() != null) {
//                c.setNom(entity.getNom());
//            }
//            if (entity.getCredentials().getUsername() != null) {
//                c.getCredentials().setUsername(entity.getCredentials().getUsername());
//            }
//            if (entity.getCredentials().getPassword() != null ) {
//                c.getCredentials().setPassword(entity.getCredentials().getPassword());
//            }
//        }
//    }
//        
//        

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }
}