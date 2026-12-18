package org.example;

import org.jgap.*;

public class KnapsackFitnessFunction extends FitnessFunction {

    private final double m_knapsackVolume;

    public static final double MAX_BOUND = 1000000000.0d;

    private static final double ZERO_DIFFERENCE_FITNESS = Math.sqrt(MAX_BOUND);

    public KnapsackFitnessFunction(double a_knapsackVolume) {
        if (a_knapsackVolume < 1 || a_knapsackVolume >= MAX_BOUND) {
            throw new IllegalArgumentException(
                    "Knapsack volumen must be between 1 and " + MAX_BOUND + ".");
        }
        m_knapsackVolume = a_knapsackVolume;
    }


    public double evaluate(IChromosome a_subject) {
        double totalVolume = getTotalVolume(a_subject);
        int numberOfItems = getTotalNumberOfItems(a_subject);
        double volumeDifference = Math.abs(m_knapsackVolume - totalVolume);
        double fitness = 0.0d;
        fitness += volumeDifferenceBonus(MAX_BOUND, volumeDifference);
        fitness -= computeItemNumberPenalty(MAX_BOUND, numberOfItems);
        return Math.max(1.0d, fitness);
    }

    protected double volumeDifferenceBonus(double a_maxFitness,
                                           double a_volumeDifference) {
        if (a_volumeDifference == 0) {
            return a_maxFitness;
        } else {
            return a_maxFitness / 2 - (a_volumeDifference * a_volumeDifference);
        }
    }


    protected double computeItemNumberPenalty(double a_maxFitness, int a_items) {
        if (a_items == 0) {
            return 0;
        } else {
            return (Math.min(a_maxFitness, a_items * a_items));
        }
    }


    public static double getTotalVolume(IChromosome a_potentialSolution) {
        double volume = 0.0d;
        for (int i = 0; i < a_potentialSolution.size(); i++) {
            volume += getNumberOfItemsAtGene(a_potentialSolution, i) * KnapsackMain.itemVolumes[i];
        }
        return volume;
    }


    public static int getNumberOfItemsAtGene(IChromosome a_potentialSolution,
                                             int a_position) {
        Integer numItems =
                (Integer) a_potentialSolution.getGene(a_position).getAllele();
        return numItems.intValue();
    }


    public static int getTotalNumberOfItems(IChromosome a_potentialSolution) {
        int totalItems = 0;
        int numberOfGenes = a_potentialSolution.size();
        for (int i = 0; i < numberOfGenes; i++) {
            totalItems += getNumberOfItemsAtGene(a_potentialSolution, i);
        }
        return totalItems;
    }
}