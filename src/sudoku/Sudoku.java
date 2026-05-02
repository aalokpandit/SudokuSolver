package sudoku;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.TreeSet;

public class Sudoku {
	private static Grid grid;
	protected static int dimention = 9;
	protected static int smallDimention = 3;
	private static String fileName;
	
	public static void main(String[] args) {
		
		if(args.length == 0) {
			System.err.println("No inputs provided, exiting...");
			System.exit(1);
		} else if(args.length == 1) {
			System.out.println("No dimention provided, proceeding with default 9x9 grid.");
			fileName = args[0];
		} else {
			try {
				dimention = Integer.parseInt(args[0]);
				double dimSqrt = Math.sqrt(dimention);
				if(dimSqrt - (int)dimSqrt != 0) {
					System.err.println("Dimention specified should be a square number e.g. 1, 4, 9...");
					System.exit(1);
				} else {
					smallDimention = (int)dimSqrt;
					fileName = args[1];
				}
			} catch(NumberFormatException nfe) {
				System.err.println("Expected number, found " + args[0]);
				System.err.println(nfe.getMessage());
			}
		}
		
		//Initiate a grid from file specified in the arguments
		try{
			if(!loadGrid(fileName)) {
				System.err.println("Encountered errors while loading grid from file, exiting...");
				System.exit(1);
			}
		} catch(NullPointerException npe) {
			System.err.println(npe.getMessage());
			System.err.println("No file specified, exiting...");
			System.exit(1);
		}
		
		System.out.println("Attempting level 1 solve:");
		for(int i = 1; !grid.isFilled() && solveLevelOne(); i++) {
			System.out.println("After attempt " + i);
			grid.printGrid();
			if(grid.isFilled()) {
				System.out.println("Solved!");
			} else {
				System.out.println("Initiating attempt " + (i+1));
			}
		}
		
		if(!grid.isFilled()) {
			System.out.println("Attempting level 2 solve:");
			grid.printGrid();
			for(int i = 1; !grid.isFilled() && solveLevelTwo(); i++) {
				System.out.println("After attempt " + i);
				grid.printGrid();
				if(grid.isFilled()) {
					System.out.println("Solved!");
				}
			}
		}
		
		if(!grid.isFilled()) {
			System.out.println("Attempting level 3 solve:");
			grid.printGrid();
			for(int i = 1; !grid.isFilled() && solveLevelThree(); i++) {
				System.out.println("After attempt " + i);
				grid.printGrid();
				if(grid.isFilled()) {
					System.out.println("Solved!");
				}
			}
		}
		
		if(!grid.isFilled()) {
			System.out.println("Need to implement a more advanced solver");
		}
	}
	
	private static boolean loadGrid(String fileName) {
		boolean loaded = false;
		FileInputStream fStream;
		int[][] cellValues = new int[dimention][dimention];
		
		try {
			fStream = new FileInputStream(fileName);
			BufferedReader br = new BufferedReader(new InputStreamReader(fStream));
			String line;
			
			int i;
			for(i = 0; (line = br.readLine()) != null && i < dimention; i++) {
				String[] lineSplit = line.split(" ");
				if(lineSplit.length < dimention) {
					System.err.println("Insufficient numbers in the row to inititate grid.");
					br.close();
					return loaded;
				} else if(lineSplit.length > dimention) {
					System.out.println("More numbers in row than needed, will ignore extra inputs.");
				}
				
				for(int j = 0; j < dimention; j++) {
					cellValues[i][j] = Integer.parseInt(lineSplit[j]);
					if(cellValues[i][j] < 0 || cellValues[i][j] > dimention) {
						System.err.println("Input numbers should be between 1 and " + dimention);
						System.err.println("Found value " + cellValues[i][j]);
						br.close();
						return loaded;
					}
				}
			}
			
			br.close();
			
			if(i < dimention) {
				System.err.println("Insufficient rows to initiate grid.");
				return loaded;
			} else {
				System.out.println("Loaded data to initiate grid, will ignore any additional rows.");
			}

		} catch (FileNotFoundException fnfe) {
			System.err.println(fnfe.getMessage());
			System.err.println("Couldn't find the specified file");
			return loaded;
		} catch (NumberFormatException nfe) {
			System.err.println(nfe.getMessage());
			System.err.println("Encountered a string where a number was expected");
			return loaded;
		} catch (IOException ioe) {
			ioe.printStackTrace();
			return loaded;
		}
				
		grid = new Grid(cellValues);
		loaded = true;
		System.out.println("Initial Grid Loaded from File");
		grid.printGrid();

		return loaded;
	}

	private static boolean solveLevelOne() {
		boolean updated = false;
		if(!grid.isFilled()) {
			Cell[][] cell = grid.getCell();
			for(int i = 0; i < dimention; i++) {
				for(int j = 0; j < dimention; j++) {
//					if(!cell[i][j].isFilled()) {System.out.println(cell[i][j]); }
					if(!cell[i][j].isFilled()) { updated |= evaluateGroup(cell[i][j], Group.Type.BOX); }
					if(!cell[i][j].isFilled()) { updated |= evaluateGroup(cell[i][j],Group.Type.ROW); }
					if(!cell[i][j].isFilled()) { updated |= evaluateGroup(cell[i][j], Group.Type.COLUMN); }
					if(!cell[i][j].isFilled() && updated) {System.out.println(cell[i][j]); }
				}
			}
		}
		
		return updated;
	}
	
	public static boolean evaluateGroup(Cell cell, Group.Type type) {
//		System.out.print("Evaluating Box: ");
		boolean updated = false;
		Group group = cell.getGroup(type);
		TreeSet<Integer> values = (TreeSet<Integer>) group.getValues();
		TreeSet<Integer> possibleValues = (TreeSet<Integer>) cell.getPossibleValues();
		updated |= possibleValues.removeAll(values);
		
		if(updated) {
			group.updatePossibleValueMap();
		}
		
//		System.out.println(possibleValues);
		if(possibleValues.size() == 1) {
			cell.setValue(possibleValues.first());
			updated = true;
		}
		
		return updated;
	}
	
	private static boolean solveLevelTwo() {
		boolean updated = false;
		for(Group.Type type : Group.Type.values()) {
			for(int i = 0; i < dimention; i++) {
				Group group = grid.getGroups(type)[i];
				group.updatePossibleValueMap();
				if(!group.isFilled()) {
					HashMap<Integer, HashSet<Cell>> possibleValueMap = group.getPossibleValueMap();
					for(int j = 1; j <= dimention; j++) {
						if(!group.getValues().contains(j) && possibleValueMap.get(j).size() == 1) {
//							((TreeSet<Integer>) possibleValueMap.get(j)).first().setValue(j);
							((Cell)(possibleValueMap.get(j).toArray()[0])).setValue(j);
							updated = true;
						}
					}
					if(updated) {
						System.out.println(type + " " + i + ": " + possibleValueMap);
					}
				} else {
					System.out.println(type + " " + i + ": Filled");
				}
			}
		}
		
		return updated;
	}
	
	private static boolean solveLevelThree() {
		boolean updated = false;
		
		for(Group.Type type : Group.Type.values()) {
			for(int i = 0 ; i < dimention; i++) {
				HashMap<Integer, HashSet<Cell>> possibleValueMap = grid.getGroups(type)[i].getPossibleValueMap();
				Object[] possibleValues = possibleValueMap.keySet().toArray();
				
//				System.out.println(type + " " + i + ":" + possibleValueMap);
				
				//Create combinations of 2 possible values
				//and a set with all the cells that have the combination as possible values
				for(int j = 0; j < possibleValues.length - 1; j++) {
					for(int k = j + 1; k < possibleValues.length; k++) {
						HashSet<Cell> cellSet = new HashSet<Cell>(possibleValueMap.get(possibleValues[j]));
						cellSet.addAll(possibleValueMap.get(possibleValues[k]));
						
						//If the set contains only 2 cells, other cells in the group cannot have these values
						if(cellSet.size() == 2) {
//							System.out.println("Found match!");
							System.out.println(cellSet);
							
							//Remove cells from mapping of other values in the group
							for(int l = 0; l < possibleValues.length; l++) {
								if(l != j && l != k ) {
									System.out.println("Removing cells from map for " + possibleValues[l]);
									updated |= possibleValueMap.get(possibleValues[l]).removeAll(cellSet);
									updated |= possibleValueMap.get(possibleValues[l]).removeAll(cellSet);
								}
							}
							
							//If the cells share another group, remove cells from possible values of those too
							for(Group.Type innerType : Group.Type.values()) {
								if(innerType != type) {
									Iterator<Cell> cellIterator = cellSet.iterator();
									Cell cell1 = cellIterator.next();
									Cell cell2 = cellIterator.next();
									if(cell1.getGroup(innerType).equals(cell2.getGroup(innerType))) {
										System.out.println("Cells share a " + innerType);
										Group sharedGroup = cell1.getGroup(innerType);
										updated |= sharedGroup.getPossibleValueMap().get(possibleValues[j]).retainAll(cellSet);
										updated |= sharedGroup.getPossibleValueMap().get(possibleValues[k]).retainAll(cellSet);
										
										Cell[] sharedGroupCells = sharedGroup.getCells();
										for(int l = 0; l < sharedGroupCells.length; l++) {
											if(!sharedGroupCells[l].isFilled() 
													&& !sharedGroupCells[l].equals(cell1) 
													&& !sharedGroupCells[l].equals(cell2)) {
												
												TreeSet<Integer> sharedCellSet = sharedGroupCells[l].getPossibleValues();
												
												if(sharedCellSet.contains(possibleValues[j])) {
													System.out.println("Removing " + possibleValues[j] + " from possible values of " + sharedGroupCells[l]);
													updated |= sharedCellSet.remove(possibleValues[j]);
												}
												
												if(sharedCellSet.contains(possibleValues[k])) {
													System.out.println("Removing " + possibleValues[k] + " from possible values of " + sharedGroupCells[l]);
													updated |= sharedCellSet.remove(possibleValues[k]);
												}
											}
										}
										
										sharedGroup.updatePossibleValueMap();
										System.out.println(sharedGroup.getPossibleValueMap());
									}
								}
							}
						}
					}
				}
			}
			
			if(updated) {
				System.out.println("Retrying Initial Solves");
				while(!grid.isFilled() && solveLevelOne());
				while(!grid.isFilled() && solveLevelTwo());
			}
		}
		
		return updated;
	}
}
