package sudoku;

public class Grid {
	private Cell[][] cells = new Cell[Sudoku.dimention][Sudoku.dimention];
	private Group[] rows = new Group[Sudoku.dimention];
	private Group[] columns = new Group[Sudoku.dimention];
	private Group[] boxes = new Group[Sudoku.dimention];

	public Grid() {
		for(int i = 0; i < Sudoku.dimention; i++) {
			for(int j = 0; j < Sudoku.dimention; j++) {
				cells[i][j] = new Cell("[" + i + "_" + j + "]");
			}
		}
		
		initiateRows();
		initiateColumns();
		initiateBoxes();
	}
	
	public Grid(int[][] values) {
		for(int i = 0; i < Sudoku.dimention; i++) {
			for(int j = 0; j < Sudoku.dimention; j++) {
				cells[i][j] = new Cell(values[i][j], "[" + i + "_" + j + "]");
			}
		}
		
		initiateRows();
		initiateColumns();
		initiateBoxes();
	}
	
	private void initiateRows( ) {
		for(int i = 0; i < Sudoku.dimention; i++) {
			Cell[] rowCells = new Cell[Sudoku.dimention];
			for(int j = 0; j < Sudoku.dimention; j++) {
				rowCells[j] = cells[i][j];
			}
			rows[i] = new Group(rowCells, Group.Type.ROW, i);
		}
	}
	
	private void initiateColumns() {
		for(int j = 0; j < Sudoku.dimention; j++) {
			Cell[] columnCells = new Cell[Sudoku.dimention];
			for(int i = 0; i < Sudoku.dimention; i++) {
				columnCells[i] = cells[i][j];
			}
			columns[j] = new Group(columnCells, Group.Type.COLUMN, j);
		}
	}
	
	private void initiateBoxes() {
		for(int i = 0; i < Sudoku.smallDimention; i++) {
			for(int j = 0; j < Sudoku.smallDimention; j++) {
				Cell[] boxCells = new Cell[Sudoku.dimention];
				for(int boxI = 0; boxI < Sudoku.smallDimention; boxI++) {
					for(int boxJ = 0; boxJ < Sudoku.smallDimention; boxJ++) {
						boxCells[boxI*Sudoku.smallDimention + boxJ] = cells[i*Sudoku.smallDimention + boxI][j*Sudoku.smallDimention + boxJ];
					}
				}
				boxes[i*Sudoku.smallDimention + j] = new Group(boxCells, Group.Type.BOX, i*Sudoku.smallDimention + j);
			}
		}
	}
	
	public void printGrid() {
		for(int i = 0; i < Sudoku.dimention; i++) {
			if(i%Sudoku.smallDimention == 0 ) {
				//Horizontal edge of the box border
				for(int x = 0; x < Sudoku.dimention - 1; x++) {
					System.out.print("----");
				}
				System.out.println();
			} else {
				System.out.println();
			}
			for(int j = 0; j < Sudoku.dimention; j++) {
				if(j%Sudoku.smallDimention == 0) {
					//Vertical Edge of the box border
					System.out.print("|");
				}
				
				if(cells[i][j].getValue() == 0) {
					//Display 0s as blanks
					System.out.print(" _ ");
				} else {
					System.out.print(" " + cells[i][j].getValue() + " ");
				}
			}
			System.out.println("|");
		}
		for(int x = 0; x < Sudoku.dimention - 1; x++) {
			System.out.print("----");
		}
		System.out.println();
	}
	
	public boolean isFilled() {
		boolean filled = true;
		for(int i = 0; i < rows.length; i++) {
			filled &= rows[i].isFilled();
			if(!filled) {
				return filled;
			}
		}
		
		return filled;
	}

	public Cell[][] getCell() {
		return cells;
	}

	public void setCell(Cell[][] cells) {
		this.cells = cells;
	}
	
	public Group[] getGroups(Group.Type type) {
		if(type == Group.Type.ROW) {
			return rows;
		} else if(type == Group.Type.COLUMN) {
			return columns;
		} else if(type == Group.Type.BOX) {
			return boxes;
		} else {
			return null;
		}
	}
}
