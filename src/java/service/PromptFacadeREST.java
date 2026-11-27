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

    
    // GET /rest/api/v1/prompt/{id}
    //    Retorna tota la informació corresponent al prompt identificat per {id}.
    //    Si el prompt no existeix, cal retornar el codi HTTP corresponent.
    //    Si el prompt és privat, només es podrà retornar si l'usuari està registrat (autentificat).
   
    
    // POST /rest/api/v1/prompt
    //    Registra un nou prompt a partir d'un document JSON proporcionat pel client.
    //    S'haurà de validar com a mínim:
    //      que el títol no sigui buit;
    //      que el contingut del prompt existeixi;
    //    que l'autor existeixi al sistema;
    //    que les eines associades al prompt existeixin.
    //    En cas correcte, es retornarà HTTP 201 Created amb l'identificador del nou prompt.
    //    Per aquesta operació cal que l'usuari estigui autentificat.
    
    
    // GET /rest/api/v1/prompt/{id}/tools
    //    Retorna la llista d'eines associades al prompt identificat per {id}.
    //    Si el prompt no existeix, o no hi ha eines associades cal retornar el codi HTTP corresponent.
    //    Si el prompt és privat, només es podrà retornar si l'usuari està registrat (autentificat).


    //PUT /rest/api/v1/prompt/{id}/tools
    //    Actualitza les eines associades al prompt identificat per {id}. El client enviarà una llista amb els identificadors de les eines que vulgui associar al prompt.
    //    Per aquesta operació cal que l'usuari estigui autentificat.
  

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }
}