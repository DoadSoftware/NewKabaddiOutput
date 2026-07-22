package com.kabaddi.containers;

import com.kabaddi.util.KabaddiUtil;

public class ScoreBug {
	
	private boolean scorebug_on_screen;
	private boolean raider_stat_on_screen;
	private boolean scorebug_ident_on_screen;
	private boolean scorebug_timer_on_screen;
	private boolean scorebug_team_fullname_on_screen;
	private boolean scorebug_team_status_on_screen;
	private boolean scorebug_home_next_revival_on_screen;
	private boolean scorebug_away_next_revival_on_screen;
	private boolean scorebug_home_time_out_on_screen;
	private boolean scorebug_away_time_out_on_screen;
	private boolean value_is_swap;
	private String Ident_section;
	private String Scorebug_which_team_raid;
	private String Scorebug_last_which_team_raid;
	private String Scorebug_h2h;
	private String Scorebug_last_h2h;
	private String Scorebug_freetext;
	private String Scorebug_last_freetext;
	private String Scorebug_PointBreak;
	private String Scorebug_last_PointBreak;
	private String Scorebug_Defender;
	private String Scorebug_last_Defender;
	private String Scorebug_Time_out_Start;
	private int home_previous_score;
	private int away_previous_score;
	private int time_out_player;
	private String Scorebug_Analytics;
	private String Scorebug_Analytics_Last;
	private String Scorebug_h2h_top;
	private String Scorebug_last_h2h_top;
	
	public ScoreBug() {
		super();
		this.scorebug_timer_on_screen = true;
		this.scorebug_team_fullname_on_screen = false;
		this.scorebug_home_next_revival_on_screen = false;
		this.scorebug_away_next_revival_on_screen = false;
		this.scorebug_home_time_out_on_screen = false;
		this.scorebug_away_time_out_on_screen = false;
		this.value_is_swap=false;
		this.Scorebug_Time_out_Start = KabaddiUtil.PAUSE;
	}
	public boolean isScorebug_on_screen() {
		return scorebug_on_screen;
	}
	public void setScorebug_on_screen(boolean scorebug_on_screen) {
		this.scorebug_on_screen = scorebug_on_screen;
	}
	public boolean isScorebug_ident_on_screen() {
		return scorebug_ident_on_screen;
	}
	public void setScorebug_ident_on_screen(boolean scorebug_ident_on_screen) {
		this.scorebug_ident_on_screen = scorebug_ident_on_screen;
	}
	public String getIdent_section() {
		return Ident_section;
	}
	public void setIdent_section(String ident_section) {
		Ident_section = ident_section;
	}
	public String getScorebug_which_team_raid() {
		return Scorebug_which_team_raid;
	}
	public void setScorebug_which_team_raid(String scorebug_which_team_raid) {
		Scorebug_which_team_raid = scorebug_which_team_raid;
	}
	public String getScorebug_last_which_team_raid() {
		return Scorebug_last_which_team_raid;
	}
	public void setScorebug_last_which_team_raid(String scorebug_last_which_team_raid) {
		Scorebug_last_which_team_raid = scorebug_last_which_team_raid;
	}
	public String getScorebug_h2h() {
		return Scorebug_h2h;
	}
	public void setScorebug_h2h(String scorebug_h2h) {
		Scorebug_h2h = scorebug_h2h;
	}
	public boolean isRaider_stat_on_screen() {
		return raider_stat_on_screen;
	}
	public void setRaider_stat_on_screen(boolean raider_stat_on_screen) {
		this.raider_stat_on_screen = raider_stat_on_screen;
	}
	public String getScorebug_PointBreak() {
		return Scorebug_PointBreak;
	}
	public void setScorebug_PointBreak(String scorebug_PointBreak) {
		Scorebug_PointBreak = scorebug_PointBreak;
	}
	public String getScorebug_last_h2h() {
		return Scorebug_last_h2h;
	}
	public void setScorebug_last_h2h(String scorebug_last_h2h) {
		Scorebug_last_h2h = scorebug_last_h2h;
	}
	public String getScorebug_freetext() {
		return Scorebug_freetext;
	}
	public void setScorebug_freetext(String scorebug_freetext) {
		Scorebug_freetext = scorebug_freetext;
	}
	public String getScorebug_last_freetext() {
		return Scorebug_last_freetext;
	}
	public void setScorebug_last_freetext(String scorebug_last_freetext) {
		Scorebug_last_freetext = scorebug_last_freetext;
	}
	public String getScorebug_last_PointBreak() {
		return Scorebug_last_PointBreak;
	}
	public void setScorebug_last_PointBreak(String scorebug_last_PointBreak) {
		Scorebug_last_PointBreak = scorebug_last_PointBreak;
	}
	public int getHome_previous_score() {
		return home_previous_score;
	}
	public void setHome_previous_score(int home_previous_score) {
		this.home_previous_score = home_previous_score;
	}
	public int getAway_previous_score() {
		return away_previous_score;
	}
	public void setAway_previous_score(int away_previous_score) {
		this.away_previous_score = away_previous_score;
	}
	public boolean isScorebug_timer_on_screen() {
		return scorebug_timer_on_screen;
	}
	public void setScorebug_timer_on_screen(boolean scorebug_timer_on_screen) {
		this.scorebug_timer_on_screen = scorebug_timer_on_screen;
	}
	public boolean isScorebug_team_fullname_on_screen() {
		return scorebug_team_fullname_on_screen;
	}
	public void setScorebug_team_fullname_on_screen(boolean scorebug_team_fullname_on_screen) {
		this.scorebug_team_fullname_on_screen = scorebug_team_fullname_on_screen;
	}
	public boolean isScorebug_home_next_revival_on_screen() {
		return scorebug_home_next_revival_on_screen;
	}
	public void setScorebug_home_next_revival_on_screen(boolean scorebug_home_next_revival_on_screen) {
		this.scorebug_home_next_revival_on_screen = scorebug_home_next_revival_on_screen;
	}
	public boolean isScorebug_away_next_revival_on_screen() {
		return scorebug_away_next_revival_on_screen;
	}
	public void setScorebug_away_next_revival_on_screen(boolean scorebug_away_next_revival_on_screen) {
		this.scorebug_away_next_revival_on_screen = scorebug_away_next_revival_on_screen;
	}
	public boolean isScorebug_home_time_out_on_screen() {
		return scorebug_home_time_out_on_screen;
	}
	public void setScorebug_home_time_out_on_screen(boolean scorebug_home_time_out_on_screen) {
		this.scorebug_home_time_out_on_screen = scorebug_home_time_out_on_screen;
	}
	public boolean isScorebug_away_time_out_on_screen() {
		return scorebug_away_time_out_on_screen;
	}
	public void setScorebug_away_time_out_on_screen(boolean scorebug_away_time_out_on_screen) {
		this.scorebug_away_time_out_on_screen = scorebug_away_time_out_on_screen;
	}
	public int getTime_out_player() {
		return time_out_player;
	}
	public void setTime_out_player(int time_out_player) {
		this.time_out_player = time_out_player;
	}
	public String getScorebug_Defender() {
		return Scorebug_Defender;
	}
	public void setScorebug_Defender(String scorebug_Defender) {
		Scorebug_Defender = scorebug_Defender;
	}
	public String getScorebug_last_Defender() {
		return Scorebug_last_Defender;
	}
	public void setScorebug_last_Defender(String scorebug_last_Defender) {
		Scorebug_last_Defender = scorebug_last_Defender;
	}
	public String getScorebug_Time_out_Start() {
		return Scorebug_Time_out_Start;
	}
	public void setScorebug_Time_out_Start(String scorebug_Time_out_Start) {
		Scorebug_Time_out_Start = scorebug_Time_out_Start;
	}
	public boolean isValue_is_swap() {
		return value_is_swap;
	}
	public void setValue_is_swap(boolean value_is_swap) {
		this.value_is_swap = value_is_swap;
	}
	public boolean isScorebug_team_status_on_screen() {
		return scorebug_team_status_on_screen;
	}
	public void setScorebug_team_status_on_screen(boolean scorebug_team_status_on_screen) {
		this.scorebug_team_status_on_screen = scorebug_team_status_on_screen;
	}
	public String getScorebug_Analytics() {
		return Scorebug_Analytics;
	}
	public void setScorebug_Analytics(String scorebug_Analytics) {
		Scorebug_Analytics = scorebug_Analytics;
	}
	public String getScorebug_Analytics_Last() {
		return Scorebug_Analytics_Last;
	}
	public void setScorebug_Analytics_Last(String scorebug_Analytics_Last) {
		Scorebug_Analytics_Last = scorebug_Analytics_Last;
	}
	public String getScorebug_h2h_top() {
		return Scorebug_h2h_top;
	}
	public void setScorebug_h2h_top(String scorebug_h2h_top) {
		Scorebug_h2h_top = scorebug_h2h_top;
	}
	public String getScorebug_last_h2h_top() {
		return Scorebug_last_h2h_top;
	}
	public void setScorebug_last_h2h_top(String scorebug_last_h2h_top) {
		Scorebug_last_h2h_top = scorebug_last_h2h_top;
	}
	
}
