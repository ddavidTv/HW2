package il.ac.tau.cs.software1.inventory;

import java.util.Arrays;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	// add the two fields:
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored
	private Collectible[] objs; // Stores the collected items.
	private int actuallyStored; // Counts the number of items currently stored.

	public NaiveInventory() {
		this.objs = new Collectible[INITIAL_CAPACITY];
		this.actuallyStored = 0;
	}

	@Override
	public void collect(Collectible collectible) { // Adds a collectible to the inventory, increasing the array capacity if necessary.
		Collectible []backupArr;

		if (this.actuallyStored == this.objs.length){
			// If the array is full (the number of items equals its length), first create a new array, 
			// twice as long, and copy the existing items into it, in the same order.
			backupArr = Arrays.copyOf(objs, 2*this.objs.length);
			objs = backupArr;
		}

		this.objs[this.actuallyStored] = collectible;
		this.actuallyStored++;
	}

	@Override
	public float getTotalWeight() { // Calculates and returns the combined weight of all stored items.
		float totalWeight = 0.0f;
		for(int i=0 ; i<this.actuallyStored ; i++){
			totalWeight += this.objs[i].getWeight(); 
		}
		return totalWeight;
	}

	@Override
	public int getCurrentCount() { // Returns the current number of items stored in the inventory.
		return this.actuallyStored;
	}

	public Collectible[] getCollArr() { // Returns the array of collectibles stored in the inventory.
		return this.objs;
	}
}
