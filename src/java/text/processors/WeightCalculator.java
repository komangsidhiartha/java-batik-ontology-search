package text.processors;

import entities.KataEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by sidhiartha on 10/5/16.
 */
public class WeightCalculator
{
    public Map<String, Integer> calculateDFs(List<KataEntity> allWords, List<List<KataEntity>> documents)
    {
        Map<String, Integer> dfs = new HashMap<>();

        for (KataEntity kata: allWords)
        {
            int count = 0;
            for(List<KataEntity> doc: documents)
            {
                if (doc.contains(kata))
                {
                    count++;
                }
            }
            dfs.put(kata.getValue(), count);
        }

        return dfs;
    }

    public Map<String, Double> calculateIDFs(List<KataEntity> allWords, Map<String, Integer> dfs, int numOfDocument)
    {
        Map<String, Double> idfs = new HashMap<>();

        for (KataEntity kata: allWords)
        {
            if (dfs.containsKey(kata.getValue()))
            {
                double idf = Math.log((double)numOfDocument / dfs.get(kata.getValue()));
                idfs.put(kata.getValue(), idf);
            } else
            {
                idfs.put(kata.getValue(), 0.0);
            }
        }

        return idfs;
    }

    public List<Map<String, Double>> calculateBobots(List<Map<String, Integer>> tfs, Map<String, Double> idfs)
    {
        List<Map<String, Double>> bobots = new ArrayList<>();

        for (Map<String, Integer> tf: tfs)
        {
            Map<String, Double> mapBobot = new HashMap<>();
            for (String key: tf.keySet())
            {
                double bobot = tf.get(key) * idfs.get(key);
                System.out.println("key " + key);
                System.out.println("tf " + tf.get(key));
                System.out.println("idf " + idfs.get(key));
                System.out.println("bobot " + bobot);
                mapBobot.put(key, bobot);
            }
            bobots.add(mapBobot);
        }
        return bobots;
    }
    
    public double calculateSVM(Map<String,Double> queryBobots, Map<String,Double> documentsBobots)
    {
        double temp = 0;
        
        for (String key: queryBobots.keySet())
        {
            temp += (queryBobots.get(key) * documentsBobots.get(key));
        }
        
        return temp / (queryBobots.size() * documentsBobots.size());
    }
}
