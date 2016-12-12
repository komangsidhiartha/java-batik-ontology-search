/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;

import entities.KataEntity;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import static main.Main.println;
import ontology.processors.OntologyReader;
import text.processors.Tokenizer;
import text.processors.WeightCalculator;

/**
 *
 * @author sidhi
 */
@WebServlet(name = "SearchServlet", urlPatterns = {"/search"})
public class SearchServlet extends HttpServlet {

    private static String[] DOKUMENS = {"/res/dokumen_1.txt", "/res/dokumen_2.txt", "/res/dokumen_3.txt"};
    
    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, URISyntaxException {
        // Ambil post 
        System.out.println(request.getParameterMap());
        String query = request.getParameter("query");
        
        String ontologiPath = getServletContext().getResource("/res/ontologi-batik.owl").toString();
        OntologyReader ontologyReader = new OntologyReader(ontologiPath);
        
        List<List<KataEntity>> tokenDokumens = new ArrayList<>();
        List<KataEntity> allWords = new ArrayList<>();
        List<Map<String, Integer>> tfs = new ArrayList<>();
        
        for (String filePath : DOKUMENS)
        {
            /*
             *  Proses tokenisasi
             */
            File file = new File(getServletContext().getResource(filePath).toURI());
            String fileContents = Tokenizer.fileReader(file);
            
            System.out.println("file content " + fileContents);
            
            boolean containQuery = false;
            for(String s: query.split(" "))
            {
                if (fileContents.contains(s))
                {
                    containQuery = true;
                    break;
                }
            }
            
            if (!containQuery)
                continue;
            
            List<KataEntity> tokens = Tokenizer.tokenFromString(fileContents);
            if (tokens == null)
            {
                continue;
            }

            tokens = Tokenizer.removeStopWordFromTokens(tokens);
            if (tokens == null)
            {
                continue;
            }

            tokens = Tokenizer.stemmingTokens(tokens);
            if (tokens == null)
            {
                continue;
            }

            for (KataEntity kata : tokens)
            {
                if (!allWords.contains(kata))
                {
                    allWords.add(kata);
                }
            }
            
            tokens = ontologyReader.queryForData(tokens);

            tokenDokumens.add(tokens);

            Map<String, Integer> counter = Tokenizer.countTextAppearances(tokens);
            if (counter == null)
            {
                continue;
            }

            tfs.add(counter);
        }
        
        System.out.println("jumlah dokumen " + tokenDokumens.size());

        println("maps " + tokenDokumens);
        
        WeightCalculator calculator = new WeightCalculator();

        Map<String, Integer> dfs = calculator.calculateDFs(allWords, tokenDokumens);
        Map<String, Double> idfs = calculator.calculateIDFs(allWords, dfs, DOKUMENS.length);
        List<Map<String, Double>> bobots = calculator.calculateBobots(tfs, idfs);
        
        List<KataEntity> queryWords = new ArrayList<>();
        
        for (String s: query.split(" "))
        {
            KataEntity entity = new KataEntity();
            entity.setValue(s);
            queryWords.add(entity);
        }
        
        Map<String, Integer> dfsQuery = calculator.calculateDFs(queryWords, tokenDokumens);
        Map<String, Double> idfsQuery = calculator.calculateIDFs(queryWords, dfs, DOKUMENS.length);
        List<Map<String, Double>> bobotsQuery = calculator.calculateBobots(tfs, idfs);
        
//        List<Map<String, Integer>> tfsQuery = new ArrayList<>();
//        tfsQuery.add(Tokenizer.countTextAppearances(queryWords));
//        
//        Map<String, Integer> dfsQuery = calculator.calculateDFs(queryWords, tokenDokumens);
//        Map<String, Double> idfsQuery = calculator.calculateIDFs(queryWords, dfsQuery, DOKUMENS.length);
//        List<Map<String, Double>> bobotsQuery = calculator.calculateBobots(tfsQuery, idfsQuery);
//        
//        System.out.println("tfs query " + tfsQuery);
//        System.out.println("dfs query " + dfsQuery);
//        System.out.println("idfs query " + idfsQuery);
//        System.out.println("bobot query " + bobotsQuery);
        
        List<Double> bobotSVMs = new ArrayList<>();
        
        for (int i = 0; i < bobotsQuery.size(); i++)
        {
            double bobotSVM = calculator.calculateSVM(bobotsQuery.get(i), bobots.get(i));
            bobotSVMs.add(bobotSVM);
        }
        
        Map<Integer, String> rankMap = new HashMap<>();
        
        for(int rank = 0; rank < bobotSVMs.size(); rank++)
        {
            double max = bobotSVMs.get(0);
            int maxIdx = 0;
            
            for (int i = 0; i < bobotSVMs.size(); i++)
            {
                if (rankMap.containsValue(DOKUMENS[i]))
                {
                    continue;
                }
                if (bobotSVMs.get(i) > max)
                {
                    max = bobotSVMs.get(i);
                    maxIdx = i;
                }
            }
            
            rankMap.put(rank, DOKUMENS[maxIdx]);
        }
        
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet SearchServlet</title>");            
            out.println("</head>");
            out.println("<body>");
            out.println("<p>query " + query + "</p>");
            out.println("<p>tf " + tfs + "</p>");
            out.println("<p>dfs " + dfs + "</p>");
            out.println("<p>idfs " + idfs + "</p>");
            out.println("<p>bobots " + bobots + "</p>");
            out.println("<p>bobot SVM " + bobotSVMs + "</p>");
            out.println("<p>rank " + rankMap + "</p>");
            
            for (Integer keys: rankMap.keySet())
            {
                out.println("<a href= " + getServletContext().getResource(rankMap.get(keys).substring(1)).toURI() 
                        + ">" + rankMap.get(keys) + "</a> <br />");
            }
            
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet SearchServlet</title>");            
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet SearchServlet at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (URISyntaxException ex) {
            throw new IOException(ex);
        }
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
