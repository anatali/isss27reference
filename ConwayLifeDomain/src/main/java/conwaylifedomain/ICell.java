package conwaylifedomain;

public interface ICell {
	void setStatus(boolean v);
	boolean isAlive();
	void switchCellState();
}
