

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Représente une enchère au second prix de type Vickrey.
 * Chaque enchérisseur peut fournir une liste de ses offres successives.
 */
public class EnchereVickrey {

    private static final Logger LOGGER = LoggerFactory.getLogger(EnchereVickrey.class);

    public static String AUCUN_GAGNANT = "Aucun gagnant";

    /**
     * Contient les données saisies pour lancer une enchère.
     */
    public record EntreesEnchere(BigDecimal prixReserve, Map<String, List<BigDecimal>> map) {
    }

    public record GagnantEtPrixFinal(String gagnant, BigDecimal prixFinal) {
    }

    /**
     * Point d'entrée de l'application : affiche le gagnant de l'enchère et le prix à payer.
     *
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        String cheminCsv = args.length > 0 ? args[0] : "entrees.csv";
        try {
            EntreesEnchere entrees = lireEntrees(Path.of(cheminCsv));
            BigDecimal prixReserve = entrees.prixReserve();
            Map<String, List<BigDecimal>> offresEncherisseur = entrees.map();

            GagnantEtPrixFinal resultat = determinerGagnantEtPrixFinal(offresEncherisseur, prixReserve);
            String gagnant = resultat.gagnant();
            BigDecimal prixFinal = resultat.prixFinal();
            LOGGER.info("========== RESULTAT DE L'ENCHERE ==========");
            LOGGER.info("Le prix de reserve : {}", prixReserve);
            LOGGER.info("Le gagnant de l'enchère : {}", gagnant);

            if (! AUCUN_GAGNANT.equals(gagnant)) {
                LOGGER.info("Le prix final à payer : {}", prixFinal);
            } else {
                LOGGER.warn("Aucun enchérisseur n'a atteint le prix de réserve.");
            }
        } catch (IOException | IllegalArgumentException erreur) {
            LOGGER.error("Impossible de lire le fichier CSV : {}", erreur.getMessage(), erreur);
        }
    }


    /**
     * Lit le prix de réserve et les offres depuis un fichier CSV.
     *
     * @param cheminCsv chemin du fichier CSV
     * @return les données de l'enchère
     * @throws IOException si le fichier ne peut pas être lu
     */
    static EntreesEnchere lireEntrees(Path cheminCsv) throws IOException {
        List<String> lignes = Files.readAllLines(cheminCsv, StandardCharsets.UTF_8);
        if (lignes.isEmpty()) {
            throw new IllegalArgumentException("Le fichier CSV est vide.");
        }

        String premiereLigne = lignes.get(0).replace("\uFEFF", "").trim();
        if (premiereLigne.isEmpty()) {
            throw new IllegalArgumentException("La première ligne doit contenir le prix de réserve.");
        }
        BigDecimal prixReserve = lireMontant(premiereLigne, "prix de réserve");

        Map<String, List<BigDecimal>> offresEncherisseur = new LinkedHashMap<>();
        for (int i = 1; i < lignes.size(); i++) {
            String ligne = lignes.get(i).trim();
            if (ligne.isEmpty()) {
                continue;
            }

            String[] champs = ligne.split(";", -1);
            String nom = champs[0].trim();
            if (nom.isEmpty()) {
                LOGGER.error("Le nom de l'enchérisseur est vide à la ligne {}.", i + 1);
                throw new IllegalArgumentException("Le nom de l'enchérisseur est vide à la ligne " + (i + 1) + ".");
            }


            List<BigDecimal> offresDeLaLigne = new ArrayList<>();
            for (int j = 1; j < champs.length; j++) {
                String saisieOffre = champs[j].trim();
                if (!saisieOffre.isEmpty()) {
                    offresDeLaLigne.add(lireMontant(saisieOffre, "offre de " + nom));
                }
            }

            offresEncherisseur.computeIfAbsent(nom, cle -> new ArrayList<>())
                    .addAll(offresDeLaLigne);
        }

        return new EntreesEnchere(prixReserve, offresEncherisseur);
    }

    private static BigDecimal lireMontant(String saisie, String description) {
        try {
            BigDecimal montant = new BigDecimal(saisie.trim().replace(',', '.'));
            if (montant.compareTo(BigDecimal.ZERO) < 0) {
                LOGGER.error("Le {} doit être positif. Valeur lue : {}", description, montant);
                throw new IllegalArgumentException("Le " + description + " doit être positif.");
            }
            return montant;
        } catch (NumberFormatException erreur) {
            LOGGER.error("Montant invalide pour le {} : {}. Erreur : {}", description, saisie, erreur.getMessage());
            throw new IllegalArgumentException("Montant invalide pour le " + description + " : " + saisie, erreur);
        }
    }

    /**
     * Détermine le gagnant et le prix final d'une enchère Vickrey.
     * Aucune offre n'est prise en compte si elle est inférieure au prix de réserve.
     * Le gagnant paie la plus forte offre soumise par un autre enchérisseur éligible,
     * ou le prix de réserve si aucune deuxième offre admissible n'existe.
     *
     * @param offresEncherisseur map associant chaque enchérisseur à ses offres
     * @param prixReserve prix minimal exigé pour qu'une offre soit admissible
     * @return le gagnant et le prix final de l'enchère
     */
    static GagnantEtPrixFinal determinerGagnantEtPrixFinal(
            Map<String, List<BigDecimal>> offresEncherisseur,
            BigDecimal prixReserve) {
        List<Map.Entry<String, BigDecimal>> offresEligibles = offresEncherisseur.entrySet().stream()
                .flatMap(entry -> entry.getValue().stream()
                        .map(offre -> Map.entry(entry.getKey(), offre)))
                .filter(entry -> entry.getValue().compareTo(prixReserve) >= 0)
                .toList();

        Optional<Map.Entry<String, BigDecimal>> offreMax = offresEligibles.stream()
                .max(Map.Entry.comparingByValue());

        if (offreMax.isEmpty()) {
            return new GagnantEtPrixFinal(AUCUN_GAGNANT, prixReserve);
        }

        String gagnant = offreMax.get().getKey();
        Optional<BigDecimal> prixFinal = offresEligibles.stream()
                .filter(entry -> !entry.getKey().equals(gagnant))
                .map(Map.Entry::getValue)
                .max(BigDecimal::compareTo);

        return new GagnantEtPrixFinal(gagnant, prixFinal.orElse(prixReserve));
    }
}