package sudoku;

import java.util.*;

public class Cell {
	private String id;
	private boolean filled;
	private int value;
	private TreeSet<Integer> possibleValues;
	private Group row;
	private Group column;
	private Group box;

	public Cell(String id) {
		this.id = id;
		this.filled = false;
		this.value = 0;
		this.possibleValues = new TreeSet<Integer>();
		for (int i = 1; i <= Sudoku.dimention; i++) {
			possibleValues.add(i);
		}
	}
	
	public Cell(int value, String id) {
		this.id = id;
		filled = value != 0;
		this.value = value;
		this.possibleValues = new TreeSet<Integer>();
		if(filled) {
			possibleValues.removeAll(possibleValues);
		} else {
			for (int i = 1; i <= Sudoku.dimention; i++) {
				possibleValues.add(i);
			}
		}
	}
	
	public boolean isFilled() {
		return filled;
	}
	
	public int getValue() {
		return value;
	}
	
	public void setValue (int value) {
		filled = value != 0;
		this.value = value;
		if(filled) {
			System.out.println(this);
			possibleValues.removeAll(possibleValues);
			
			//Add this as a filled value to the related box, row and column
			box.addValue(value);
			row.addValue(value);
			column.addValue(value);
		}
	}
	
	public Group getGroup(Group.Type type) {
		if(type == Group.Type.ROW) {
			return row;
		} else if(type == Group.Type.COLUMN) {
			return column;
		} else if(type == Group.Type.BOX) {
			return box;
		} else {
			return null;
		}
	}
	
	public void setGroup(Group group, Group.Type type) {
		if(type == Group.Type.ROW) {
			this.row = group;
		} else if(type == Group.Type.COLUMN) {
			this.column = group;
		} else if(type == Group.Type.BOX) {
			this.box = group;
		}
	}
	
	public TreeSet<Integer> getPossibleValues() {
		return possibleValues;
	}

	public void setPossibleValues(TreeSet<Integer> possibleValues) {
		this.possibleValues = possibleValues;
	}
	
	public String toString() {
		if(filled) {
			return id + " - " + value;
		} else {
			return id + ":" + possibleValues;
		}
	}
}
