package tetris;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Score {
    private static final String SCORE_FILE = "tetris_highscore.dat";
    private int highScore;

    public Score() {
    	//Chemin pour trouver le fichier et reinitialiser le meilleur score comme si on avait supprimer l'app
    	System.out.println("Chemin du fichier de score:");
        System.out.println(new File(SCORE_FILE).getAbsolutePath());
        
        loadHighScore();
    }

    /**
     * Charge le meilleur score depuis le fichier
     */
    private void loadHighScore() {
        try {
            if (Files.exists(Paths.get(SCORE_FILE))) {
                BufferedReader reader = new BufferedReader(new FileReader(SCORE_FILE));
                String line = reader.readLine();
                if (line != null) {
                    highScore = Integer.parseInt(line);
                }
                reader.close();
            } else {
                highScore = 0;
            }
        } catch (IOException | NumberFormatException e) {
            highScore = 0;
            System.err.println("Erreur lors du chargement du score: " + e.getMessage());
        }
    }

    /**
     * Sauvegarde le meilleur score dans le fichier
     */
    private void saveHighScore() {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(SCORE_FILE));
            writer.write(String.valueOf(highScore));
            writer.close();
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde du score: " + e.getMessage());
        }
    }

    /**
     * Vérifie si le score actuel bat le record et le met à jour si nécessaire
     * @param currentScore le score actuel
     * @return true si c'est un nouveau record
     */
    public boolean updateHighScore(int currentScore) {
        if (currentScore > highScore) {
            highScore = currentScore;
            saveHighScore();
            return true;
        }
        return false;
    }

    /**
     * Retourne le meilleur score
     */
    public int getHighScore() {
        return highScore;
    }

    /**
     * Réinitialise le meilleur score à 0
     * Appelez cette méthode pour "supprimer" le score sauvegardé
     */
    public void resetHighScore() {
        highScore = 0;
        saveHighScore();
    }
}