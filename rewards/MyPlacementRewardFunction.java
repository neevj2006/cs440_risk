package pas.risk.rewards;

import edu.bu.pas.risk.GameView;
import edu.bu.pas.risk.agent.rewards.RewardFunction;
import edu.bu.pas.risk.agent.rewards.RewardType;
import edu.bu.pas.risk.territory.Territory;
import edu.bu.pas.risk.TerritoryOwnerView;

public class MyPlacementRewardFunction extends RewardFunction<Territory> {

    private final int myAgentId;

    public MyPlacementRewardFunction(final int agentId) {
        super(RewardType.HALF_TRANSITION, agentId);
        this.myAgentId = agentId;
    }

    public double getLowerBound() {
        return -50.0;
    }

    public double getUpperBound() {
        return 50.0;
    }

    @Override
    public double getStateReward(final GameView state) {
        return 0.0;
    }

    @Override
    public double getHalfTransitionReward(final GameView state, final Territory action) {

        double reward = 0.0;
        boolean hasEnemyNeighbor = false;

        for (Territory neighbor : action.adjacentTerritories()) {
            TerritoryOwnerView neighborTov = state.getTerritoryOwners().get(neighbor);

            if (neighborTov.getOwner() != this.myAgentId) {
                hasEnemyNeighbor = true;
                reward += neighborTov.getArmies();
            }
        }

        if (!hasEnemyNeighbor) {
            reward = -50.0;
        }

        return Math.max(getLowerBound(), Math.min(getUpperBound(), reward));
    }

    @Override
    public double getFullTransitionReward(final GameView state,
            final Territory action,
            final GameView nextState) {
        return 0.0;
    }
}