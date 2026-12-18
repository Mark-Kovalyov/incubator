package org.example;

import java.io.*;
import org.jgap.*;
import org.jgap.data.*;
import org.jgap.impl.*;
import org.jgap.xml.*;
import org.w3c.dom.*;

public class KnapsackMain {

    private static final int MAX_ALLOWED_EVOLUTIONS = 140;

    public final static double[] itemVolumes = {
            50.2d, 14.8d, 27.5d, 6800.0d, 25.0d, 4.75d, 95.36d, 1500.7d, 18365.9d,
            83571.1d};

    public final static String[] itemNames = {
            "Torch", "Banana", "Miniradio", "TV", "Gameboy", "Small thingie",
            "Medium thingie", "Big thingie", "Huge thingie", "Gigantic thingie"};

    public static void findItemsForVolume(double a_knapsackVolume)
            throws Exception {

        Configuration conf = new DefaultConfiguration();
        conf.setPreservFittestIndividual(true);

        FitnessFunction myFunc = new KnapsackFitnessFunction(a_knapsackVolume);
        conf.setFitnessFunction(myFunc);

        Gene[] sampleGenes = new Gene[itemVolumes.length];
        for (int i = 0; i < itemVolumes.length; i++) {
            sampleGenes[i] = new IntegerGene(conf, 0,
                    (int) Math.ceil(a_knapsackVolume /
                            itemVolumes[i]));
        }
        IChromosome sampleChromosome = new Chromosome(conf, sampleGenes);
        conf.setSampleChromosome(sampleChromosome);

        conf.setPopulationSize(50);

        Genotype population;
        try {
            Document doc = XMLManager.readFile(new File("knapsackJGAP.xml"));
            population = XMLManager.getGenotypeFromDocument(conf, doc);
        }
        catch (FileNotFoundException fex) {
            population = Genotype.randomInitialGenotype(conf);
        }
        //population = Genotype.randomInitialGenotype(conf);

        for (int i = 0; i < MAX_ALLOWED_EVOLUTIONS; i++) {
            population.evolve();
        }

        DataTreeBuilder builder = DataTreeBuilder.getInstance();
        IDataCreators doc2 = builder.representGenotypeAsDocument(population);

        XMLDocumentBuilder docbuilder = new XMLDocumentBuilder();
        Document xmlDoc = (Document) docbuilder.buildDocument(doc2);
        XMLManager.writeFile(xmlDoc, new File("knapsackJGAP.xml"));

        IChromosome bestSolutionSoFar = population.getFittestChromosome();

        System.out.println("The best solution has a fitness value of " + bestSolutionSoFar.getFitnessValue());
        System.out.println("It contained the following: ");
        int count;
        double totalVolume = 0.0d;
        for (int i = 0; i < bestSolutionSoFar.size(); i++) {
            count = ( (Integer) bestSolutionSoFar.getGene(i).getAllele()).intValue();
            if (count > 0) {
                System.out.println("\t " + count + " x " + itemNames[i]);
                totalVolume += itemVolumes[i] * count;
            }
        }
        System.out.println("\nFor a total volume of " + totalVolume + " ccm");
        System.out.println("Expected volume was " + a_knapsackVolume + " ccm");
        System.out.println("Volume difference is " +
                Math.abs(totalVolume - a_knapsackVolume) + " ccm");
    }


    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Syntax: " + KnapsackMain.class.getName() + " <volume>");
        }
        else {
            try {
                double volume = Double.parseDouble(args[0]);
                if (volume < 1 || volume >= KnapsackFitnessFunction.MAX_BOUND) {
                    System.out.println("The <volume> argument must be between 1 and "
                            +
                            (KnapsackFitnessFunction.MAX_BOUND - 1)
                            + " and can be a decimal.");
                }
                else {
                    try {
                        findItemsForVolume(volume);
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            catch (NumberFormatException e) {
                System.out.println(
                        "The <volume> argument must be a valid double value");
            }
        }
    }
}
