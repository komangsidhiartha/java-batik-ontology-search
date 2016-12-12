package main;

import entities.KataEntity;
import ontology.processors.OntologyReader;
import text.processors.Tokenizer;
import text.processors.WeightCalculator;

import java.io.File;
import java.util.*;

/**
 * Created by sidhiartha on 10/5/16.
 */
public class Main
{
    private static boolean IS_DEBUGGING = true;
    private static String[] DOKUMENS = {"./web/res/dokumen_1.txt", "./web/res/dokumen_2.txt", "./web/res/dokumen_3.txt"};

    private static String[] JENIS_BATIKS = {"Batik Cirebon", "Batik Kraton", "Batik Madura", "Batik Pekalongan",
            "Batik Pesisir", "Batik Solo", "Batik Yogyakarta"};
    private static String[] ASAL_BATIKS = {"Cirebon", "Garut", "Madura", "Pekalongan", "Solo", "Yogyakarta"};
    private static String[] CORAK_BATIKS = {"Alas-alasan", "Arakan Mendung", "Bebas", "Buketan", "Buketan Pagi-sore",
            "Burung Hong", "Caleng", "Canting Madura", "Capung", "Cemukiran", "Ceplok Purbonegoro",
            "Ceplok Sari Rembogo", "Ceplok Sri Wedari", "Cupat Manggu", "Dobi Gesengan", "Dobi Kiki", "Garis Patah",
            "Gentongan", "Ikan Laut", "Jaksa", "Jawa Hokokai Pagi-Sore", "Jlaprang", "Kawung", "Kawung Dwi Warna",
            "Kawung Purbonegoro", "Keraton", "Kesatriyan", "Kompeni", "Kontemporer", "Kupu-kupu", "Kupu-kupu Setaman",
            "Liong", "Lung Khanti", "Madubranta", "Muddaningrat Yogya", "Naga", "Oti Semen", "Palang Grompol",
            "Palang Grompol Ceplak", "Parang Barong", "Parang Rusak", "Pisan Bali", "Primis", "Rerang Pita", "Sawat",
            "Sekar Jagad", "Sembagen Huk", "Sepatu", "Sido Asih", "Sido Luruh", "Sido Mukti", "Taman Warna-warni",
            "Truntum", "Truntum Simping Mas", "Udan Liris"};
    private static String[] WARNA_BATIKS = {"Alami", "Atraktif", "Bebas", "Bervariasi", "Cerah", "Mencolok",
            "Soga Coklat", "Soga Jawa", "Soga Putih", "Warna Alam", "Warna Babar", "Warna Sogan"};

    public static void main(String[] args)
    {
        String userQuery = "";

        Scanner scanner = new Scanner(System.in);
        
        String ontologyPath = "./res/ontologi-batik.owl";
        OntologyReader ontologyReader = new OntologyReader(ontologyPath);
        
        System.out.println("Inputkan kata yang ingin dicari");
        userQuery = scanner.nextLine();
        
        List<List<KataEntity>> tokenDokumens = new ArrayList<>();
        List<KataEntity> allWords = new ArrayList<>();
        List<Map<String, Integer>> tfs = new ArrayList<>();

        for (String filePath : DOKUMENS)
        {
            /*
             *  Proses tokenisasi
             */
            File file = new File(filePath);
            String fileContents = Tokenizer.fileReader(file);
            
            boolean containQuery = false;
            for(String s: userQuery.split(" "))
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

        dfs.keySet().stream().filter((key) -> (key.contains("yogya"))).forEachOrdered((key) -> {
            println(key + " = " + dfs.get(key));
        });
        
        idfs.keySet().stream().filter((key) -> (key.contains("yogya"))).forEachOrdered((key) -> {
            println(key + " = " + idfs.get(key));
        });
        
        bobots.forEach((map) -> {
            map.keySet().stream().filter((key) -> (key.contains("yogya"))).forEachOrdered((key) -> {
                println(key + " = " + map.get(key));
            });
        });

//        println("dfs " + dfs);
//        println("idfs " + idfs);
//        println("tfs " + tfs);
//        println("bobots " + bobots);
    }

    public static void println(String text)
    {
        if (IS_DEBUGGING)
        {
            System.out.println(text);
        }
    }
}
