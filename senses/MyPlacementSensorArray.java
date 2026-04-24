package pas.risk.senses;

import edu.bu.jmat.Matrix;
import edu.bu.pas.risk.GameView;
import edu.bu.pas.risk.agent.senses.PlacementSensorArray;
import edu.bu.pas.risk.territory.Territory;
import edu.bu.pas.risk.TerritoryOwnerView;

public class MyPlacementSensorArray extends PlacementSensorArray {

    public static final int NUM_FEATURES = 5;
    private final int myAgentId;

    public MyPlacementSensorArray(final int agentId) {
        super(agentId);
        this.myAgentId = agentId;
    }

    @Override
    public Matrix getSensorValues(final GameView state,
            final int numRemainingArmies,
            final Territory territory) {

        Matrix features = Matrix.zeros(1, NUM_FEATURES);

        // Fetch the dynamic state for this specific territory
        TerritoryOwnerView targetTov = state.getTerritoryOwners().get(territory);

        features.set(0, 0, targetTov.getOwner() == this.myAgentId ? 1.0 : -1.0);
        features.set(0, 1, targetTov.getArmies() / 10.0);
        features.set(0, 2, numRemainingArmies / 10.0);

        int enemyNeighbors = 0;
        int enemyTroops = 0;

        for (Territory neighbor : territory.adjacentTerritories()) {
            TerritoryOwnerView neighborTov = state.getTerritoryOwners().get(neighbor);

            if (neighborTov.getOwner() != this.myAgentId) {
                enemyNeighbors++;
                enemyTroops += neighborTov.getArmies();
            }
        }

        features.set(0, 3, (double) enemyNeighbors);
        features.set(0, 4, enemyTroops / 10.0);

        return features;
    }
}