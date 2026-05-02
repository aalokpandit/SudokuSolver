package sudoku;

import java.util.*;

public class Group {
	private int id;
	private Cell[] cells = new Cell[Sudoku.dimention];
	private Type type;
	private Set<Integer> values = new TreeSet<Integer>();
	private HashMap<Integer, HashSet<Cell>> possibleValueMap = new HashMap<Integer, HashSet<Cell>>();
	
	public static enum Type {
		ROW,
		COLUMN,
		BOX
	}
	
	public Group(Cell[] cells, Type type, int id) {
		if (cells.length != Sudoku.dimention) {
			System.err.println("Incompatibe array length");
		} else {
			this.id = id;
			this.cells = cells;
			this.type = type;
			initiatePossibleValueMap();
			for(int i = 0; i < this.cells.length; i++) {
				this.values.add(this.cells[i].getValue());
				this.cells[i].setGroup(this, type);
			}
			this.values.remove(0);
			updatePossibleValueMap();
//			System.out.println(this);
		}
	}
	
	public Cell[] getCells() {
		return cells;
	}

	public void setCells(Cell[] cells) {
		this.cells = cells;
	}

	public Set<Integer> getValues() {
		return values;
	}

	public void setValues(Set<Integer> values) {
		this.values = values;
	}
	
	public HashMap<Integer, HashSet<Cell>> getPossibleValueMap() {
		return possibleValueMap;
	}

	public void setPossibleValueMap(HashMap<Integer, HashSet<Cell>> possibleValueMap) {
		this.possibleValueMap = possibleValueMap;
	}
	
	public Type getType() {
		return this.type;
	}
	
	public void setType(Type type) {
		this.type = type;
	}

	public boolean isFilled() {
		boolean filled = true;
		for(int i = 0; i < cells.length; i++) {
			filled &= cells[i].isFilled();
			if(!filled) {
				return filled;
			}
		}
		
		return filled;
	}
		
	private void initiatePossibleValueMap() {
//		System.out.println("Initiating value map for " + type + " " + id);
		for(int i = 1; i <= Sudoku.dimention; i++) {
			HashSet<Cell> valueSet = new HashSet<Cell>();
			for(int j = 0; j < Sudoku.dimention; j++) {
				if(!cells[j].isFilled()) {
					valueSet.add(cells[j]);
				}
			}
			possibleValueMap.put(i, valueSet);
		}
//		System.out.println(possibleValueMap);
	}
	
	public void updatePossibleValueMap() {
//		System.out.println("Updating possible value map for " + type + " " + id);
		
		//Remove mapping for any filled values
		for(int value : values) {
			if(possibleValueMap.containsKey(value)) {
				possibleValueMap.remove(value);
			}
		}
		
		//Remove any filled cells and any cells not having appropriate possible value from mappings
		for(int i = 0; i < Sudoku.dimention; i++) {
			for(int j = 1; j <= Sudoku.dimention; j++) {
				if(possibleValueMap.containsKey(j) && possibleValueMap.get(j).contains(cells[i])) {
					if(cells[i].isFilled() || !cells[i].getPossibleValues().contains(j)) {
						possibleValueMap.get(j).remove(cells[i]);
					} 
				}
			}
		}
		
//		System.out.println(possibleValueMap);
	}
	
	public String toString() {
		String string = type + " " + id + ": ";
		if(type == Type.ROW || type == Type.COLUMN) {
			for(int i = 0; i < Sudoku.dimention; i++) {
				string += " " + cells[i].getValue();
			}
		} else {
			for(int i = 0; i < Sudoku.smallDimention; i++) {
				string += "\n";
				for(int j = 0; j < Sudoku.smallDimention; j++) {
					string += " " + cells[i*Sudoku.smallDimention + j].getValue();
				}
			}
		}
		
		return string;
	}
	
	public void addValue(int value) {
		if(values.add(value)) {
			for(int i = 0; i < cells.length; i++) {
				if(!cells[i].isFilled()) {
					TreeSet<Integer> possibleValues = cells[i].getPossibleValues();
					if(possibleValues.remove(value) && possibleValues.size() == 1) {
						cells[i].setValue(possibleValues.first());
					}
				}
			}
			updatePossibleValueMap();
		}
	}
}
