import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EnchereVickreyTest {

    @TempDir
    Path dossierTemp;

    private static BigDecimal bd(String valeur) {
        return new BigDecimal(valeur);
    }

    @Test
    void doitRetournerLencherisseurAyantLoffreLaPlusElevee() {
        Map<String, List<BigDecimal>> offres = Map.of(
                "Encherisseur1", List.of(bd("90.0"), bd("110.0"), bd("120.0")),
                "Encherisseur2", List.of(bd("95.0"), bd("105.0"), bd("115.0"))
        );

        assertEquals("Encherisseur1", EnchereVickrey.determinerGagnantEtPrixFinal(offres, bd("70.0")).gagnant());
    }

    @Test
    void doitRespecterLePrixDeReserve() {
        Map<String, List<BigDecimal>> offres = Map.of(
                "Encherisseur1", List.of(bd("60.0"), bd("65.0")),
                "Encherisseur2", List.of(bd("72.0"), bd("75.0"))
        );

        assertEquals("Encherisseur2", EnchereVickrey.determinerGagnantEtPrixFinal(offres, bd("70.0")).gagnant());
    }

    @Test
    void doitRetournerAucunGagnantSiToutesLesOffresSontSousLaReserve() {
        Map<String, List<BigDecimal>> offres = Map.of(
                "Encherisseur1", List.of(bd("50.0"), bd("60.0")),
                "Encherisseur2", List.of(bd("55.0"), bd("65.0"))
        );

        assertEquals(EnchereVickrey.AUCUN_GAGNANT, EnchereVickrey.determinerGagnantEtPrixFinal(offres, bd("70.0")).gagnant());
    }

    @Test
    void doitRetournerAucunGagnantPourUneMapVideEncherisseur() {
        assertEquals(EnchereVickrey.AUCUN_GAGNANT, EnchereVickrey.determinerGagnantEtPrixFinal(Map.<String, java.util.List<BigDecimal>>of(), bd("70.0")).gagnant());
    }

    /**
     * correspond à l'offre la plus élevée soumise par un enchérisseur non gagnant,
     * à condition que cette offre soit supérieure ou égale au prix de réserve.
     */
    @Test
    void doitRetournerLePrixFinal() {
        Map<String, List<BigDecimal>> offres = Map.of(
                "Encherisseur1", List.of(bd("90.0"), bd("110.0"), bd("120.0")),
                "Encherisseur2", List.of(bd("95.0"), bd("105.0"), bd("115.0")),
                "Encherisseur3", List.of(bd("80.0"), bd("85.0"), bd("90.0"))
        );

        assertEquals(bd("115.0"),
                EnchereVickrey.determinerGagnantEtPrixFinal(offres, bd("70.0")).prixFinal());
    }

    /**
     * Aucune offre éligible, le prix de réserve est retenu.
     */
    @Test
    void doitRetournerLePrixDeReserveQuandIlNyAQuunEncherisseurEligible() {
        Map<String, List<BigDecimal>> offres = Map.of(
                "Encherisseur1", List.of(bd("90.0"), bd("100.0")),
                "Encherisseur2", List.of(bd("50.0"), bd("60.0"))
        );

        assertEquals(bd("70.0"),
                EnchereVickrey.determinerGagnantEtPrixFinal(offres, bd("70.0")).prixFinal());
    }

    /**
     * Toutes les offres sont au dessous de la reserve, le prix de réserve est retenu
     */
    @Test
    void doitRetournerLePrixDeReserveSiToutesLesOffresSontSousLaReserve() {
        Map<String, List<BigDecimal>> offres = Map.of(
                "Encherisseur1", List.of(bd("50.0"), bd("60.0")),
                "Encherisseur2", List.of(bd("55.0"), bd("65.0"))
        );

        assertEquals(bd("70.0"),
                EnchereVickrey.determinerGagnantEtPrixFinal(offres, bd("70.0")).prixFinal());
    }

    /**
     * Aucune offre n'est soumise, le prix de réserve est retenu
     */
    @Test
    void doitLireLesEntreesDepuisUnFichierCsv() throws IOException {
        Path fichier = dossierTemp.resolve("entrees.csv");
        Files.writeString(fichier,
                "70,0\nEncherisseur1;90,5;110,0\nEncherisseur2;95,0\n",
                StandardCharsets.UTF_8);

        EnchereVickrey.EntreesEnchere entrees = EnchereVickrey.lireEntrees(fichier);

        assertEquals(bd("70.0"), entrees.prixReserve());
        assertEquals(List.of(bd("90.5"), bd("110.0")),
                entrees.map().get("Encherisseur1"));
        assertEquals(List.of(bd("95.0")), entrees.map().get("Encherisseur2"));
    }

    @Test
    void doitRetournerLePrixDeReservePourUneMapVide() {
        assertEquals(bd("70.0"),
                EnchereVickrey.determinerGagnantEtPrixFinal(Map.<String, java.util.List<BigDecimal>>of(), bd("70.0")).prixFinal());
    }
}
