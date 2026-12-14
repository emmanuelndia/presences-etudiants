package presences.export;

import presences.modele.FicheAppel;

import java.io.IOException;

/**
 * Interface commune aux exporteurs de fiches de présence.
 */
public interface Exporteur {

    void exporter(FicheAppel fiche, String chemin) throws IOException;
}
