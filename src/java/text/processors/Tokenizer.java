package text.processors;

import entities.KataEntity;
import jsastrawi.morphology.DefaultLemmatizer;
import jsastrawi.morphology.Lemmatizer;
import main.Main;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * Created by sidhiartha on 10/5/16.
 */
public class Tokenizer
{
    private static Lemmatizer lemmatizer;

    public static String fileReader(File file)
    {
        try (BufferedReader reader = new BufferedReader(new FileReader(file)))
        {
            String fileContents = "";
            String line;
            while ((line = reader.readLine()) != null)
            {
                fileContents += line + "\n";
            }
            return fileContents;
        } catch (IOException e)
        {
            System.out.println("Terjadi kesalahan dalam membaca file.\n" +
                    "Untuk lebih jelasnya baca stack trace di bawah ini:");
            e.printStackTrace();
            return null;
        }
    }


    public static List<KataEntity> tokenStringFromFile(File file)
    {
        String fileContents = fileReader(file);

        if (fileContents == null)
        {
            return null;
        }

        return tokenFromString(fileContents);
    }

    public static List<KataEntity> tokenFromString(String texts)
    {
        StringTokenizer tokenizer = new StringTokenizer(texts, " \t\n\r\f`~!@#$%^&*()_-=+[{]}\\|;:'\",<.>/?", false);

        List<KataEntity> tokens = new ArrayList<>();
        while (tokenizer.hasMoreTokens())
        {
            KataEntity entity = new KataEntity();
            entity.setValue(tokenizer.nextToken().toLowerCase());
            tokens.add(entity);
        }
        return tokens;
    }

    public static List<KataEntity> removeStopWordFromTokens(List<KataEntity> texts)
    {
        String fileContents = fileReader(new File("./res/stop-words.txt"));

        if (fileContents == null)
        {
            return texts;
        }

        List<KataEntity> results = new ArrayList<>();
        List<String> stopWords = Arrays.asList(fileContents.split("\n"));
        for (KataEntity text : texts)
        {
            if (stopWords.contains(text.getValue()))
            {
//                Main.println("Remove " + text);
            } else
            {
                results.add(text);
            }
        }

        return results;
    }

    public static List<KataEntity> stemmingTokens(List<KataEntity> texts)
    {
        if (lemmatizer == null)
        {
            // Mulai setup JSastrawi, cukup dijalankan 1 kali

            // JSastrawi lemmatizer membutuhkan kamus kata dasar
            // dalam bentuk Set<String>
            Set<String> dictionary = new HashSet<>();

            // Memuat file kata dasar dari distribusi JSastrawi
            // Jika perlu, anda dapat mengganti file ini dengan kamus anda sendiri
            String fileContents = fileReader(new File("./res/root-words.txt"));

            if (fileContents == null)
            {
                return texts;
            }

            Collections.addAll(dictionary, fileContents.split("\n"));

            lemmatizer = new DefaultLemmatizer(dictionary);
            // Selesai setup JSastrawi
            // lemmatizer bisa digunakan berkali-kali
        }

        List<KataEntity> results = new ArrayList<>();
        for (KataEntity text: texts)
        {
            String stemWord = lemmatizer.lemmatize(text.getValue());
            KataEntity entity = new KataEntity();
            entity.setValue(stemWord);
//            Main.println(text + " --> " + stemWord);
            results.add(entity);
        }

        return results;
    }

    public static Map<String, Integer> countTextAppearances(List<KataEntity> texts)
    {
        Map<String, Integer> map = new HashMap<>();

        for (KataEntity text : texts)
        {
            int count = 0;
            if (map.containsKey(text.getValue()))
            {
                count = map.get(text.getValue());
            }
            
            if (text.isExistInOntology())
                count += 10;
            else
                count++;
            map.put(text.getValue(), count);
        }

        return map;
    }
}
