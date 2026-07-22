package com.kabaddi.containers;

import java.util.Arrays;

public class LowerThird 
{	
	private int numberOfSubLines;
	private String highlight_Dehighlight;
	private int TitlesText;
	private int TextStat;
	private int StatsText;
	private int LeftText;
	private int RightText;
	private String[] Position;
	
	public LowerThird(String highlight_Dehighlight,int numberOfSubLines, int titlesText, int textStat,int statsText, int leftText,
			int rightText,String[] position) {
		super();
		
		this.highlight_Dehighlight = highlight_Dehighlight;
		this.numberOfSubLines = numberOfSubLines;
		this.TitlesText = titlesText;
		this.TextStat = textStat;
		this.StatsText = statsText;
		this.LeftText = leftText;
		this.RightText = rightText;
		this.Position = position;
	}

	public LowerThird() {
		super();
	}
	
	public int getNumberOfSubLines() {
		return numberOfSubLines;
	}

	public void setNumberOfSubLines(int numberOfSubLines) {
		this.numberOfSubLines = numberOfSubLines;
	}

	public int getTitlesText() {
		return TitlesText;
	}

	public void setTitlesText(int titlesText) {
		TitlesText = titlesText;
	}

	public int getStatsText() {
		return StatsText;
	}

	public void setStatsText(int statsText) {
		StatsText = statsText;
	}

	public int getLeftText() {
		return LeftText;
	}

	public void setLeftText(int leftText) {
		LeftText = leftText;
	}

	public int getRightText() {
		return RightText;
	}

	public void setRightText(int rightText) {
		RightText = rightText;
	}

	public String[] getPosition() {
		return Position;
	}

	public void setPosition(String[] position) {
		Position = position;
	}

	public String getHighlight_Dehighlight() {
		return highlight_Dehighlight;
	}

	public void setHighlight_Dehighlight(String highlight_Dehighlight) {
		this.highlight_Dehighlight = highlight_Dehighlight;
	}

	public int getTextStat() {
		return TextStat;
	}

	public void setTextStat(int textStat) {
		TextStat = textStat;
	}

	@Override
	public String toString() {
		return "LowerThird [numberOfSubLines=" + numberOfSubLines + ", highlight_Dehighlight=" + highlight_Dehighlight
				+ ", TitlesText=" + TitlesText + ", TextStat=" + TextStat + ", StatsText=" + StatsText + ", LeftText="
				+ LeftText + ", RightText=" + RightText + ", Position=" + Arrays.toString(Position) + "]";
	}

}