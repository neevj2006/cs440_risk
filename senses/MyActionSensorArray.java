package pas.risk.senses;

import edu.bu.jmat.Matrix;
import edu.bu.pas.risk.GameView;
import edu.bu.pas.risk.action.Action;
import edu.bu.pas.risk.agent.senses.ActionSensorArray;

public class MyActionSensorArray extends ActionSensorArray {

    // 4 Action Types: Attack, Fortify, Redeem, NoAction
    public static final int NUM_FEATURES = 4;

    public MyActionSensorArray(final int agentId) {
        super(agentId);
    }

    @Override
    public Matrix getSensorValues(final GameView state,
            final int actionCounter,
            final Action action) {

        Matrix features = Matrix.zeros(1, NUM_FEATURES);
        String actionType = action.getClass().getSimpleName();

        // One-Hot Encoding the action type
        if (actionType.contains("Attack")) {
            features.set(0, 0, 1.0);
        } else if (actionType.contains("Fortify")) {
            features.set(0, 1, 1.0);
        } else if (actionType.contains("Redeem")) {
            features.set(0, 2, 1.0);
        } else {
            // NoAction or fallback
            features.set(0, 3, 1.0);
        }

        return features;
    }
}