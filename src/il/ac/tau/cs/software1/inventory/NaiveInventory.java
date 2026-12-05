package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible[] inventory = new Collectible[INITIAL_CAPACITY];
	private int count = 0;

	@Override
	public void collect(Collectible collectible) {
		if (this.count < this.inventory.length) {
			this.inventory[this.count++] = collectible;
		}
		else {
			Collectible[] new_inventory = new Collectible[this.inventory.length * 2];
			System.arraycopy(this.inventory, 0, new_inventory, 0, this.inventory.length);
			new_inventory[this.inventory.length] = collectible;
			this.inventory = new_inventory;
			this.count++;
		}
	}

	@Override
	public float getTotalWeight() {
		float weight = 0.f;
		for (Collectible item : this.inventory) {
			if (item != null) {
				weight += item.getWeight();
			}
		}
		return weight;
	}

	@Override
	public int getCurrentCount() {
		return this.count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return this.inventory;
	}
}
