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
	private Collectible []objs; 
	private int actuallyStored = -1;

	public NaiveInventory() {
		this.objs = new Collectible[INITIAL_CAPACITY];
		this.actuallyStored = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		Collectible []backupArr;

		if (this.actuallyStored == this.objs.length){
			// If the array is full (the number of items equals its length), first create a new array, 
			// twice as long, and copy the existing items into it, in the same order.
			backupArr = Arrays.copyOf(objs, 2*this.objs.length);
			objs = backupArr;
		}

		this.objs[this.actuallyStored-1] = collectible;
		this.actuallyStored++;
	}

	@Override
	public float getTotalWeight() {
		float totalWeight = 0.0f;
		for(int i=0 ; i<this.actuallyStored ; i++){
			totalWeight =+ this.objs[i].getWeight(); 
		}
		return totalWeight;
	}

	@Override
	public int getCurrentCount() {
		return this.actuallyStored;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return this.objs;
	}
}
