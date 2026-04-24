package pas.risk.agent;

// SYSTEM IMPORTS
import edu.bu.jnn.layers.*;
import edu.bu.jnn.models.Sequential;

import edu.bu.pas.risk.GameView;
import edu.bu.pas.risk.action.Action;
import edu.bu.pas.risk.agent.NeuralQAgent;
import edu.bu.pas.risk.agent.rewards.RewardFunction;
import edu.bu.pas.risk.agent.senses.*;
import edu.bu.pas.risk.model.DualDecoderModel;
import edu.bu.pas.risk.territory.Territory;

import java.util.List;
import java.util.Random;

// JAVA PROJECT IMPORTS
import pas.risk.rewards.MyActionRewardFunction;
import pas.risk.rewards.MyPlacementRewardFunction;
import pas.risk.senses.MyActionSensorArray;
import pas.risk.senses.MyPlacementSensorArray;
import pas.risk.senses.MyStateSensorArray;

public class RiskQAgent extends NeuralQAgent {

    // --- PHASE 3: EXPLORATION TRACKING ---
    private long ageCounter = 0;
    private final double INITIAL_EPSILON = 1.0; // Start 100% random
    private final double MIN_EPSILON = 0.05; // Never go below 5% random (prevents getting stuck)
    private final double DECAY_RATE = 0.99995; // Slow decay as the agent plays thousands of games

    public RiskQAgent(int agentId) {
        super(agentId);
    }

    /**
     * Calculates the current exploration probability based on the agent's age.
     * Uses exponential decay: epsilon = max(MIN_EPSILON, INITIAL_EPSILON *
     * (DECAY_RATE ^ age))
     */
    private double getExplorationRate() {
        this.ageCounter++;
        double currentEpsilon = INITIAL_EPSILON * Math.pow(DECAY_RATE, this.ageCounter);
        return Math.max(MIN_EPSILON, currentEpsilon);
    }

    // --- NEURAL NETWORK INITIALIZATION ---
    public DualDecoderModel initModel() {
        // These now dynamically pull 84, 4, and 5 from the classes we updated in Phase
        // 1
        final int numStateFeatures = MyStateSensorArray.NUM_FEATURES;
        final int numActionFeatures = MyActionSensorArray.NUM_FEATURES;
        final int numPlacementFeatures = MyPlacementSensorArray.NUM_FEATURES;

        final int stateEncodingDim = 64;

        // 1. ENCODER: Takes in the 84-feature board state
        Sequential encoder = new Sequential();
        encoder.add(new Dense(numStateFeatures, 128));
        encoder.add(new Tanh());
        encoder.add(new Dense(128, stateEncodingDim));

        // 2. ACTION DECODER: stateEncodingDim (64) + numActionFeatures (4) = 68
        final int actionDecoderInputDim = stateEncodingDim + numActionFeatures;
        Sequential actionDecoder = new Sequential();
        actionDecoder.add(new Dense(actionDecoderInputDim, 32));
        actionDecoder.add(new Sigmoid());
        actionDecoder.add(new Dense(32, 1));

        // 3. PLACEMENT DECODER: stateEncodingDim (64) + numPlacementFeatures (5) = 69
        final int placementDecoderInputDim = stateEncodingDim + numPlacementFeatures;
        Sequential placementDecoder = new Sequential();
        placementDecoder.add(new Dense(placementDecoderInputDim, 32));
        placementDecoder.add(new Sigmoid());
        placementDecoder.add(new Dense(32, 1));

        return new DualDecoderModel(encoder, actionDecoder, placementDecoder);
    }

    // --- SENSOR SUITES ---
    @Override
    public StateSensorArray createStateSensors() {
        return new MyStateSensorArray(this.agentId());
    }

    @Override
    public ActionSensorArray createActionSensors() {
        return new MyActionSensorArray(this.agentId());
    }

    @Override
    public PlacementSensorArray createPlacementSensors() {
        return new MyPlacementSensorArray(this.agentId());
    }

    // --- REWARD FUNCTIONS ---
    @Override
    public RewardFunction<Action> createActionReward() {
        return new MyActionRewardFunction(this.agentId());
    }

    @Override
    public RewardFunction<Territory> createPlacementReward() {
        return new MyPlacementRewardFunction(this.agentId());
    }

    // --- UTILITIES ---
    public static <T> T chooseRandom(final List<T> list, final Random random) {
        return list.get(random.nextInt(list.size()));
    }

    // --- EXPLORATION ACTIONS (What to do when ignoring the model) ---
    @Override
    public Action getExplorationRedeemAction(final GameView game, final int actionCounter,
            final boolean canRedeemCards) {
        return chooseRandom(this.getRedeemActions(game, actionCounter, canRedeemCards, true), new Random());
    }

    @Override
    public Action getExplorationAttackActionRedeemIfForced(final GameView game, final int actionCounter,
            final boolean canRedeemCards) {
        return chooseRandom(this.getAttackRedeemActions(game, actionCounter, canRedeemCards), new Random());
    }

    @Override
    public Action getExplorationFortifySkipAction(final GameView game, final int actionCounter,
            final boolean canRedeemCards) {
        return chooseRandom(this.getFortifyActions(game, actionCounter, canRedeemCards), new Random());
    }

    @Override
    public Territory getExplorationPlacement(final GameView game, final boolean isDuringSetup,
            final int remainingArmies) {
        return chooseRandom(this.getPotentialPlacements(game, isDuringSetup, remainingArmies), new Random());
    }

    // --- EXPLORATION DECISIONS (When to ignore the model) ---
    @Override
    public boolean shouldExploreRedeemMovePhase(final GameView game, final int actionCounter,
            final boolean canRedeemCards) {
        return (new Random()).nextDouble() < getExplorationRate();
    }

    @Override
    public boolean shouldExploreAttackRedeemIfForcedMovePhase(final GameView game, final int actionCounter,
            final boolean canRedeemCards) {
        return (new Random()).nextDouble() < getExplorationRate();
    }

    @Override
    public boolean shouldExploreFortifySkipMovePhase(final GameView game, final int actionCounter,
            final boolean canRedeemCards) {
        return (new Random()).nextDouble() < getExplorationRate();
    }

    @Override
    public boolean shouldExplorePlacementPhase(final GameView game, final boolean isDuringSetup,
            final int remainingArmies) {
        return (new Random()).nextDouble() < getExplorationRate();
    }
}