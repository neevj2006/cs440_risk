package pas.risk.rewards;

import edu.bu.pas.risk.GameView;
import edu.bu.pas.risk.action.Action;
import edu.bu.pas.risk.agent.rewards.RewardFunction;
import edu.bu.pas.risk.agent.rewards.RewardType;
import edu.bu.pas.risk.TerritoryOwnerView;

public class MyActionRewardFunction extends RewardFunction<Action> {

    private final int myAgentId;

    public MyActionRewardFunction(final int agentId) {
        super(RewardType.FULL_TRANSITION, agentId);
        this.myAgentId = agentId;
    }

    public double getLowerBound() {
        return -100.0;
    }

    public double getUpperBound() {
        return 100.0;
    }

    @Override
    public double getStateReward(final GameView state) {
        return 0.0;
    }

    @Override
    public double getHalfTransitionReward(final GameView state, final Action action) {
        return 0.0;
    }

    @Override
    public double getFullTransitionReward(final GameView state,
            final Action action,
            final GameView nextState) {

        int myTerritoriesBefore = 0, myArmiesBefore = 0, enemyArmiesBefore = 0;
        int myTerritoriesAfter = 0, myArmiesAfter = 0, enemyArmiesAfter = 0;

        for (TerritoryOwnerView tov : state.getTerritoryOwners()) {
            if (tov.getOwner() == this.myAgentId) {
                myTerritoriesBefore++;
                myArmiesBefore += tov.getArmies();
            } else {
                enemyArmiesBefore += tov.getArmies();
            }
        }

        for (TerritoryOwnerView tov : nextState.getTerritoryOwners()) {
            if (tov.getOwner() == this.myAgentId) {
                myTerritoriesAfter++;
                myArmiesAfter += tov.getArmies();
            } else {
                enemyArmiesAfter += tov.getArmies();
            }
        }

        double reward = 0.0;
        reward += (myTerritoriesAfter - myTerritoriesBefore) * 50.0;
        reward += (enemyArmiesBefore - enemyArmiesAfter) * 2.0;
        reward -= (myArmiesBefore - myArmiesAfter) * 1.0;

        return Math.max(getLowerBound(), Math.min(getUpperBound(), reward));
    }
}