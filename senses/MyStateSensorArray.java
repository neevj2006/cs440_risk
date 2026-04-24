package pas.risk.senses;

import edu.bu.jmat.Matrix;
import edu.bu.pas.risk.GameView;
import edu.bu.pas.risk.agent.senses.StateSensorArray;
import edu.bu.pas.risk.TerritoryOwnerView;

public class MyStateSensorArray extends StateSensorArray {

    public static final int NUM_FEATURES = 84;
    private final int myAgentId;

    public MyStateSensorArray(final int agentId) {
        super(agentId);
        this.myAgentId = agentId;
    }

    @Override
    public Matrix getSensorValues(final GameView state) {
        Matrix features = Matrix.zeros(1, NUM_FEATURES);

        int i = 0;
        // Iterate directly over the owners registry, which gives us everything we need
        for (TerritoryOwnerView tov : state.getTerritoryOwners()) {
            if (i >= 42)
                break; // Safety bound

            double ownership = (tov.getOwner() == this.myAgentId) ? 1.0 : -1.0;
            double armies = tov.getArmies() / 10.0;

            features.set(0, i * 2, ownership);
            features.set(0, i * 2 + 1, armies);

            i++;
        }

        return features;
    }
}