package ontology.processors;

import entities.KataEntity;
import main.Main;
import org.apache.jena.ontology.OntModelSpec;
import org.apache.jena.query.*;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;

import java.util.*;

/**
 * Created by sidhiartha on 10/5/16.
 */
public class OntologyReader
{
    private static String PREFIXES = "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#>\n" +
            "PREFIX owl: <http://www.w3.org/2002/07/owl#>\n" +
            "PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>\n" +
            "PREFIX xsd: <http://www.w3.org/2001/XMLSchema#>\n" +
            "PREFIX kita: <http://www.semanticweb.org/sidhiartha/ontologies/2016/8/ontologi-batik#>\n";

    private final Model model;

    public OntologyReader(String filePath)
    {
        model = ModelFactory.createOntologyModel(OntModelSpec.OWL_MEM_RULE_INF);
        model.read(filePath);
    }
    
    public List<KataEntity> queryForData(List<KataEntity> documents)
    {
        String queryString = PREFIXES + "SELECT ?subject ?object " +
                        "WHERE { ?subject ?p ?object ." +
                        "?p a owl:DatatypeProperty }";
                
        Main.println(queryString);
        Query query = QueryFactory.create(queryString);
        List<String> ontologies = new ArrayList<>();

        try (QueryExecution qexec = QueryExecutionFactory.create(query, model)) 
        {
            ResultSet results = qexec.execSelect() ;
            
            while(results.hasNext())
            {
                QuerySolution solution = results.next();
                
                if (solution.get("object").isLiteral())
                    ontologies.add(solution.get("object").asLiteral().getString().toLowerCase());
                
                if (solution.get("object").isResource())
                    ontologies.add(solution.get("object").asResource().toString().toLowerCase());
            }
        }
                    
        for (int i = 0; i < documents.size(); i++)
        {
            if (ontologies.contains(documents.get(i).getValue()))
            {
                documents.get(i).setExistInOntology(true);
            }
        }
        
        return documents;
    }

    public List<Map<String, String>> queryForData(String jenis, String asal, String corak, String warna)
    {
        String queryJenis;
        if (jenis.equals(""))
        {
            queryJenis = "?jenis";
        } else
        {
            queryJenis = "kita:" + jenis;
        }

        String queryAsal;
        if (asal.equals(""))
        {
            queryAsal = "?asal";
        } else
        {
            queryAsal = "kita:" + asal;
        }

        String queryCorak;
        if (corak.equals(""))
        {
            queryCorak = "?corak";
        } else
        {
            queryCorak = "kita:" + corak;
        }

        String queryWarna;
        if (warna.equals(""))
        {
            queryWarna = "?warna";
        } else
        {
            queryWarna = "kita:" + warna;
        }

        return this.queryForDataPrivate(queryJenis, queryAsal, queryCorak, queryWarna);
    }

    private List<Map<String, String>> queryForDataPrivate(String jenis, String asal, String corak, String warna)
    {
        String queryString = PREFIXES + "SELECT ?jenis ?asal ?corak ?warna\n" +
                "WHERE { \n" +
                "\t" + jenis + " kita:isJenisFrom " + asal + " .\n" +
                "\t" + corak + " kita:isCorakFrom " + jenis + " .\n" +
                "\tOPTIONAL {\n" +
                "\t\t" + warna + " kita:isBahanWarnaFrom " + jenis + " .\n" +
                "\t}\n" +
                "}";

        Main.println(queryString);
        Query query = QueryFactory.create(queryString);

        try (QueryExecution qexec = QueryExecutionFactory.create(query, model)) {
            ResultSet results = qexec.execSelect() ;
            List<Map<String, String>> result = new ArrayList<>();

            for ( ; results.hasNext() ; )
            {
                Map<String, String> map = new HashMap<>();
                QuerySolution solution = results.nextSolution() ;
                Iterator<String> varNames = solution.varNames();

                while (varNames.hasNext())
                {
                    String varName = varNames.next();
                    map.put(varName, solution.getResource(varName).getLocalName());
                }
                result.add(map);
            }

            return result;
        }
    }
}
