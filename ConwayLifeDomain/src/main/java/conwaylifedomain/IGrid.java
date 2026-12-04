package conwaylifedomain;

public interface IGrid {
	  public int getRowsNum();
	  public int getColsNum();
	  public void setCellValue(int x, int y, boolean state);
	  public ICell getCell(int x, int y);
	  public boolean getCellValue(int x, int y);
	  public void reset();
	  public boolean[][] repAsBoolArray();  //Utility for canvas
}
