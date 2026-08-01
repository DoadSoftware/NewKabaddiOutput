var match_data,home_team,away_team,home_team_name,away_team_name,session_match,which_gfx,preview;
function processWaitingButtonSpinner(whatToProcess) 
{
	switch (whatToProcess) {
	case 'START_WAIT_TIMER': 
		$('.spinner-border').show();
		$(':button').prop('disabled', true);
		break;	
	case 'END_WAIT_TIMER': 
		$('.spinner-border').hide();
		$(':button').prop('disabled', false);
		break;
	}
}
function secondsTimeSpanToHMS(s) {
  var m = Math.floor(s / 60); //Get remaining minutes
  s -= m * 60;
  return (m < 10 ? '0' + m : m) + ":" + (s < 10 ? '0' + s : s); //zero padding on minutes and seconds
}
function millisToMinutesAndSeconds(millis) {
  var m = Math.floor(millis / 60000);
  var s = ((millis % 60000) / 1000).toFixed(0);
  return (m < 10 ? '0' + m : m) + ":" + (s < 10 ? '0' + s :s);
}
function getGraphicTitle(graphic) {
	switch (graphic) {

		// Full Frame
		case 'POPULATE-FF-MATCHID':
			return 'Match ID';
			
		case 'POPULATE-LT_MATCH_PROMO':
			return 'LT Match Promo';

		case 'POPULATE-FF-SCORELINE':
			return 'Scoreline';
		

		case 'POPULATE-FF-MATCHSTATS':
			return 'Match Statistics';

		case 'POPULATE-FF-TEAMS':
			return 'Teams';

		case 'POPULATE-FF-DOUBLE_TEAMS':
			return 'Double Teams';

		case 'POPULATE-FF_HOME_PLAYERPROFILE':
			return 'Home Player Profile';

		case 'POPULATE-FF_AWAY_PLAYERPROFILE':
			return 'Away Player Profile';

		case 'POPULATE-FF_TEAM_LINEUP':
			return 'Team Lineup With Image';

		case 'POPULATE-FF_TEAM_SUB':
			return 'Team Substitutes';

		case 'POPULATE-FF_TEAM_SQUAD':
			return 'Team Squad';

		case 'POPULATE-FF_SQUAD':
			return 'Starting 7 With Subs';

		case 'POPULATE-FF_MATCH_PROMO':
			return 'Match Promo';
			
		case 'POPULATE-FF-DOUBLE_MATCH_PROMO':
			return 'Double Match Promo';

		case 'POPULATE-FF-POINTS_TABLE':
			return 'Points Table';

		case 'POPULATE-FF-ORDER_OF_PLAY':
			return 'Order of Play';

		// Lower Third
		case 'POPULATE-LT-MATCHID':
			return 'LT Match ID';

		case 'POPULATE-LT-SCORELINE':
			return 'LT Scoreline';

		case 'POPULATE-LT-LEADERBOARD':
			return 'LT Leaderboard';

		case 'POPULATE-LT_TODAY_TOP_PERFORMER':
			return 'LT Today Top Performer';

		case 'POPULATE-LT_GRAPHICS':
			return 'LT Graphics';

		// Leaderboard / Top Performer
		case 'POPULATE-LEADERBOARD':
			return 'Leaderboard';

		case 'POPULATE-TODAY_TOP_PERFORMER':
			return "Today's Top Performer";

		// Name Super
		case 'POPULATE-L3-NAMESUPER':
			return 'LT Name Super DB';

		case 'POPULATE-L3-NAMESUPER_PLAYER_HOME':
			return 'Home Name Super';

		case 'POPULATE-L3-NAMESUPER_PLAYER_AWAY':
			return 'Away Name Super';
			
		case 'POPULATE-L3-STAFF':
			return 'LT Namesuper Staff';

		case 'POPULATE-L3-NAMESUPER-CARD':
			return 'LT Player Card';
			
		case 'POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES':
			return 'LT Super Raid/Tackle';
			
		// Player Stats
		case 'POPULATE-L3-PLAYER_RAID_IN_MATCH':
			return 'Player Raid Stats';

		case 'POPULATE-L3-PLAYER_TACKLE_IN_MATCH':
			return 'Player Tackle Stats';

		case 'POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH':
			return 'Player All Round Stats';

		case 'POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH':
			return 'Last Five Raids';

		// Others
		case 'POPULATE-L3-SUB':
			return 'Substitution';
		
		case'POPULATE-INFOBAR-STANDINGS':
			return 'Team Standings';

		case 'POPULATE-L3-SUB_BUG':
			return 'Substitution Bug';

		case 'POPULATE-L3-SUPER_POINT':
			return 'LT HIgh 5 & Super 10';

		case 'POPULATE-L3-THIS_SERIES_HOME':
			return 'This Series';

		case 'POPULATE-BUGS_DB':
			return 'Bugs';

		default:
			return 'Graphic Options';
	}
}
function processModalPopUp(whatToProcess,titleText,dataToUse) 
{
	switch (whatToProcess) {
 	case 'VIEW-PREVIEW':
	  $('.modal-content').height(800);
	  $('#preview_image').fadeIn("fast").attr('src',URL.createObjectURL(
			new Blob([new Uint8Array(dataToUse.file_data)], {type: dataToUse.content_type})));

	  document.getElementById('my_document_preview_header').innerHTML = titleText;
	  $('#modal_gfx_cancel_btn').show();
	  $('#modal_gfx_cancel_btn').attr('onclick','processButtonClick(this)');
	  $('#modal_gfx_animate_in_btn').show();
	  $('#modal_gfx_animate_in_btn').attr('onclick','processButtonClick(this)');
	  $('.my_document_preview_modal').modal('show');
	  
	  break;
	}
}
function getPlayerMatchStats(dataToProcess,playerId){
	var value='';
	for(var k = 0; k <= dataToProcess.length - 1; k++){
		if(dataToProcess[k].playerId == playerId){
			if(dataToProcess[k].player_on_court == '' && dataToProcess[k].player_revival_order == ''){
				value = 'blue';
			}else if(dataToProcess[k].player_on_court != '' && dataToProcess[k].player_revival_order == ''){
				value = 'green';
			}else if(dataToProcess[k].player_on_court == '' && dataToProcess[k].player_revival_order != ''){
				value = 'red';
			}
		}
	}
	return value ;
}
function processButtonClick(whichInput)
{
	switch ($(whichInput).attr('id')) {
	case 'modal_gfx_cancel_btn':
   		$('.my_document_preview_modal').modal('hide');
		break;
	case 'modal_gfx_animate_in_btn':
		switch(which_gfx){
		//FF
		case 'POPULATE-BUGS_DB':
			processKabaddiProcedures('ANIMATE-IN-BUGS_DB');
			break;
		case 'POPULATE-FF-POINTS_TABLE':
			processKabaddiProcedures('ANIMATE-IN-POINTS_TABLE');
			break;
		case 'POPULATE-LEADERBOARD': 
			processKabaddiProcedures('ANIMATE-IN-LEADERBOARD');	
			break;
		case 'POPULATE-TODAY_TOP_PERFORMER':
			processKabaddiProcedures('ANIMATE-IN-TODAY_TOP_PERFORMER');	
			break;
		case 'POPULATE-FF-MATCHID':
			processKabaddiProcedures('ANIMATE-IN-FF_MATCHID');		
			break;
		case 'POPULATE-FF-SCORELINE':
			processKabaddiProcedures('ANIMATE-IN-FF_SCORELINE');		
			break;
		case 'POPULATE-FF-MATCHSTATS':
			processKabaddiProcedures('ANIMATE-IN-FF_MATCHSTATS');		
			break;
		case 'POPULATE-FF-TEAMS':
			processKabaddiProcedures('ANIMATE-IN-FF_TEAMS');		
			break;
		case 'POPULATE-FF_HOME_PLAYERPROFILE':
			processKabaddiProcedures('ANIMATE-IN-FF_HOME_PLAYERPROFILE');
			break;
		case 'POPULATE-FF_AWAY_PLAYERPROFILE':
			processKabaddiProcedures('ANIMATE-IN-FF_AWAY_PLAYERPROFILE');
			break;
		case 'POPULATE-FF_TEAM_LINEUP':
			processKabaddiProcedures('ANIMATE-IN-FF_TEAM_LINEUP');
			break;
		case 'POPULATE-FF_MATCH_PROMO':
			processKabaddiProcedures('ANIMATE-IN-FF_MATCH_PROMO');
			$('#select_graphic_options_div').empty();
			document.getElementById('select_graphic_options_div').style.display = 'none';
			$("#select_event_div").show();
			$("#match_configuration").show();
			$("#kabaddi_div").show();
			break;
		case 'POPULATE-FF-DOUBLE_TEAMS':
			processKabaddiProcedures('ANIMATE-IN-FF_DOUBLE_TEAMS');	
			break;
		case 'POPULATE-FF_SQUAD':
			processKabaddiProcedures('ANIMATE-IN-FF_SQUAD');
			break;
		case "POPULATE-FF-SUBSTITUTES":
			processKabaddiProcedures('ANIMATE-IN-FF_SUBSTITUTES');
			break;
		
		//LT
		
		case 'POPULATE-L3-SUB':
			processKabaddiProcedures('ANIMATE-IN-LT_SUB');
			break;
		case 'POPULATE-LT_TODAY_TOP_PERFORMER':
			processKabaddiProcedures('ANIMATE-IN-LT_TODAY_TOP_PERFORMER');
			break;
		case 'POPULATE-LT-LEADERBOARD':
			processKabaddiProcedures('ANIMATE-IN-LT-LEADERBOARD');
			break;
		case "POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH":
			processKabaddiProcedures('ANIMATE-IN-PLAYER_LAST_FIVE_RAID_IN_MATCH');
			break;
		case 'POPULATE-L3-STAFF':
			processKabaddiProcedures('ANIMATE-LT-STAFF');
			break;
		case "POPULATE-LT-SCORELINE":
			processKabaddiProcedures('ANIMATE-LT-SCORELINE');
			break;
		case "POPULATE-LT-MATCHID":
			processKabaddiProcedures('ANIMATE-LT-MATCHID');
			break;
		case 'POPULATE-MINI-POINTS_TABLE': 
			processKabaddiProcedures('ANIMATE-MINI-POINTS_TABLE');
			break;
		case 'POPULATE-MINI-AS_STANDING':
			processKabaddiProcedures('ANIMATE-MINI-AS_STANDING');
			break;
		case 'POPULATE-LT_GRAPHICS':
			processKabaddiProcedures('ANIMATE-LT_GRAPHICS');
			break;
		case 'POPULATE-L3-THIS_SERIES_HOME':
			processKabaddiProcedures('ANIMATE-IN-THIS_SERIES_STATS_HOME');
			break; 
		case 'POPULATE-L3-SUPER_POINT':
			processKabaddiProcedures('ANIMATE-IN-SUPER_POINT');
			break;
		case 'POPULATE-L3-NAMESUPER':
			processKabaddiProcedures('ANIMATE-IN-NAMESUPER');
			break;
		case 'POPULATE-L3-NAMESUPER_PLAYER_HOME':
			processKabaddiProcedures('ANIMATE-IN-NAMESUPER_PLAYER_HOME');
			break;
		case 'POPULATE-L3-NAMESUPER_PLAYER_AWAY':
			processKabaddiProcedures('ANIMATE-IN-NAMESUPER_PLAYER_AWAY');
			break;
		case 'POPULATE-L3-NAMESUPER-CARD':
			processKabaddiProcedures('ANIMATE-IN-NAMESUPER_CARD');				
			break;	
		case 'POPULATE-L3-PLAYER_TACKLE_IN_MATCH':
			processKabaddiProcedures('ANIMATE-IN-PLAYER_TACKLE_IN_MATCH');
			break;
		case 'POPULATE-L3-PLAYER_RAID_IN_MATCH':
			processKabaddiProcedures('ANIMATE-IN-PLAYER_RAID_IN_MATCH');
			break;
		case 'POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH':
			processKabaddiProcedures('ANIMATE-IN-PLAYER_ALL_ROUND_IN_MATCH');
			break;
		}
		$('.my_document_preview_modal').modal('hide');
		break;
	}
	
}

function initialiseForm(whatToProcess, dataToProcess)
{
	switch (whatToProcess) {
	case 'TIME':
		if(match_data) {
			if(document.getElementById('match_time_hdr')) {
				document.getElementById('match_time_hdr').innerHTML = 'MATCH TIME : ' + 
					millisToMinutesAndSeconds(match_data.clock.matchTotalMilliSeconds);
			}
		}
		break;
	case 'UPDATE-CONFIG':
		document.getElementById('configuration_file_name').value = $('#select_configuration_file option:selected').val();
		document.getElementById('selectedBroadcaster').value = dataToProcess.broadcaster;
		document.getElementById('preMatchName').value = dataToProcess.preMatchName;
		document.getElementById('vizIPAddress').value = dataToProcess.ipAddress;
		document.getElementById('vizPortNumber').value = dataToProcess.portNumber;
		document.getElementById('primaryVariousOptions').value = dataToProcess.primaryVariousOptions;
		document.getElementById('vizSecondaryIPAddress').value = dataToProcess.secondaryipAddress;
		document.getElementById('vizSecondaryPortNumber').value = dataToProcess.secondaryportNumber;
		document.getElementById('selectedPreview').value = dataToProcess.preview;
		break;
	}
}
function uploadFormDataToSessionObjects(whatToProcess)
{
	var formData = new FormData();
	var url_path;

	$('input, select, textarea').each(
		function(index){  
			if($(this).is("select")) {
				formData.append($(this).attr('id'),$('#' + $(this).attr('id') + ' option:selected').val());  
			} else {
				formData.append($(this).attr('id'),$(this).val());  
			}	
		}
	);
	
	switch(whatToProcess.toUpperCase()) {
	case 'RESET_MATCH':
		url_path = 'reset_and_upload_match_setup_data';
		break;
	case 'SAVE_MATCH':
		url_path = 'upload_match_setup_data';
		break;
	}
	
	$.ajax({    
		headers: {'X-CSRF-TOKEN': $('meta[name="_csrf"]').attr('content')},
        url : url_path,     
        data : formData,
        cache: false,
        contentType: false,
        processData: false,
        type: 'POST',     
        success : function(data) {

        	switch(whatToProcess.toUpperCase()) {
        	case 'RESET_MATCH':
        		alert('Match has been reset');
        		processWaitingButtonSpinner('END_WAIT_TIMER');
        		break;
        	case 'SAVE_MATCH':
        		document.setup_form.method = 'post';
        		document.setup_form.action = 'setup_to_match';
        	   	document.setup_form.submit();
        		break;
        	}
        	
        },    
        error : function(e) {    
       	 	console.log('Error occured in uploadFormDataToSessionObjects with error description = ' + e);     
        }    
    });		
	
}
function processUserSelectionData(whatToProcess,dataToProcess){
	//alert(whatToProcess);
	switch (whatToProcess) {
	case 'LOGGER_FORM_KEYPRESS':
		switch (dataToProcess) {
		case 'Escape':
			$('#select_graphic_options_div').empty();
			document.getElementById('select_graphic_options_div').style.display = 'none';
			$("#select_event_div").show();
			$("#match_configuration").show();
			$("#kabaddi_div").show();
			break;
		case ' ': //space bar
			processKabaddiProcedures('CLEAR-ALL');
			break;
			
		case 'a':
			processKabaddiProcedures('SWAP_DATA');
			break;
			
		case 'ArrowUp': //InfoBarIN
			processKabaddiProcedures('INFOBAR-IN');
			break;
		case 'ArrowDown': //InfoBarOUT
			processKabaddiProcedures('INFOBAR-OUT');
			break;
		case 'ArrowLeft': //InfoBarIN
			processKabaddiProcedures('INFOBAR-LEFT');
			break;
		case 'ArrowRight': //InfoBarOUT
			processKabaddiProcedures('INFOBAR-RIGHT');
			break;	
			
		case '-': //-
			if(confirm('It will Also Delete Your Preview from Directory...\r\n\r\n Are You Sure To Animate Out?') == true){
				processKabaddiProcedures('ANIMATE-OUT');
			}
			break;
		case '=': //=
			processKabaddiProcedures('ANIMATE-OUT-SCOREBUG');
			break;
		case 'Alt_r'://DATA READ
			processKabaddiProcedures('RE_READ');
			break;
		case 'Alt_v'://Player Data Read
			processKabaddiProcedures('RE_READ_API_PLAYER_DATA');
			break;	
		case '1': case '2': // Key 1 to 4
			document.getElementById('which_keypress').value = parseInt(dataToProcess);
			break;	
		case 'Control_F1':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-INFOBAR-IDENT';
			addItemsToList('IDENT-OPTIONS',null);
			break;
		case 'Shift_F1'://Ident Data
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-INFOBAR-IDENT_DATA';
			addItemsToList('IDENT_HEAD_DATA-OPTIONS',null);
			break;
		
		case 'Control_v': //Play Off
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-PLAYOFFTREE';
			addItemsToList('PLAYOFFTREE-OPTIONS',null);
			break;	
		case 'F1': //Infobar Animate In
			processKabaddiProcedures('POPULATE-SCOREBUG');
			break;
		
		case 'r': //raider
			processKabaddiProcedures('POPULATE-RAIDER_STATS');
			break;
		case 'Shift_E': //raider
			processKabaddiProcedures('POPULATE-RAIDER_STATS_PHOTO');
			break;
		case 't': //raider Out
			processKabaddiProcedures('ANIMATE-OUT-SELECT_RAIDER');
			break;
		case 'e': //raider Out
			processKabaddiProcedures('ANIMATE-OUT-CLOCK');
			break;
		case 'w': //raider Out
			processKabaddiProcedures('ANIMATE-IN-TEAM_FULLNAME');
			break;
		case 'x': //Status On Off
			processKabaddiProcedures('ANIMATE-IN-TEAM_STATUS_ON_OFF');
			break;
			
		case 'h': //home next revival
			processKabaddiProcedures('POPULATE-HOME_NEXT_REVIVAL');
			break;
		case 'j': //home next revival
			processKabaddiProcedures('POPULATE-AWAY_NEXT_REVIVAL');
			break;
		case 'Alt_p': //phase wise
			processKabaddiProcedures('POPULATE-PHASE');
			break;
			
		case 'F3': //home player time out
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-INFOBAR-HOME_TIME_OUT';
			addItemsToList('HOME_TIME_OUT',match_data);
			//processKabaddiProcedures('POPULATE-HOME_TIME_OUT');
			break;
		case 'F4': //away player time out
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-INFOBAR-AWAY_TIME_OUT';
			addItemsToList('AWAY_TIME_OUT',match_data);
			//processKabaddiProcedures('POPULATE-AWAY_TIME_OUT');
			break;
		case 'Alt_3': //home defender
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-INFOBAR-STANDINGS';
			addItemsToList('TEAM_STANDINGS',match_data);
			break;
		case 'F9': //home defender
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-INFOBAR-HOME_DEFENDER';
			addItemsToList('HOME_DEFENDER',match_data);
			break;
		case 'F11': //away defender
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-INFOBAR-AWAY_DEFENDER';
			addItemsToList('AWAY_DEFENDER',match_data);
			break;
			
		case 'o': //Out InfoBar Stats
			processKabaddiProcedures('ANIMATE-OUT-SCOREBUG_STATS');
			break;
		case 'Alt_1'://HeadToHead
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-INFOBAR-H2H';
			addItemsToList('HEAD_TO_HEAD-OPTIONS',null);
			break;
		case 'Control_1':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-INFOBAR-H2H_TOP';
			addItemsToList('HEAD_TO_HEAD_TOP-OPTIONS',null);
			break;
		case 'Alt_2'://PointBreak
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-INFOBAR-PB';
			addItemsToList('POINTSBREAK-OPTIONS',null);
			break;
		case 'Alt_d'://Lt Last 5 raids
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			
			processKabaddiProcedures('INFOBAR_FREETEXT_GRAPHICS-OPTIONS');
			break;
		case 'Control_q'://Lt Last 5 raids
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH';
			addItemsToList('PLAYER_LAST_FIVE_RAIDS',match_data);
			break;
		case '3':
			processKabaddiProcedures('ANIMATE-IN-DO_N_DIE_HOME');
			break;
		case '4':
			processKabaddiProcedures('ANIMATE-IN-SUPER_RAID_HOME');	
			break;
		case 'Alt_4':
			processKabaddiProcedures('ANIMATE-IN-SUPER_RAID_HOME_BIG');	
			break;
		case '5':
			processKabaddiProcedures('ANIMATE-IN-SUPER_TACKLE_HOME');	
			break;
		case 'Alt_5':
			processKabaddiProcedures('ANIMATE-IN-SUPER_TACKLE_HOME_BIG');	
			break;
		case '6':
			processKabaddiProcedures('ANIMATE-IN-ALL_OUT_HOME');	
			break;
		case 'Alt_6':
			processKabaddiProcedures('ANIMATE-IN-ALL_OUT_HOME_BIG');	
			break;
		case '7':
			processKabaddiProcedures('ANIMATE-IN-SUPER_RAID_AWAY');	
			break;
		case 'Alt_7':
			processKabaddiProcedures('ANIMATE-IN-SUPER_RAID_AWAY_BIG');	
			break;
		case '8':
			processKabaddiProcedures('ANIMATE-IN-SUPER_TACKLE_AWAY');
			break;
		case 'Alt_8':
			processKabaddiProcedures('ANIMATE-IN-SUPER_TACKLE_AWAY_BIG');
			break;
		case '9':
			processKabaddiProcedures('ANIMATE-IN-ALL_OUT_AWAY');
			break;
		case 'Alt_9':
			processKabaddiProcedures('ANIMATE-IN-ALL_OUT_AWAY_BIG');
			break;
		case '0':
			processKabaddiProcedures('ANIMATE-IN-DO_N_DIE_AWAY');
			break;
		case 'u':
			processKabaddiProcedures('ANIMATE-IN-SUPER_POINT_DIRECTORE');
			break;
		case 'b':
			processKabaddiProcedures('ANIMATE-IN-BONUS_ON_HOME');
			break;
		case 'c':
			processKabaddiProcedures('ANIMATE-IN-BONUS_ON_AWAY');
			break;
		case 'g':
			processKabaddiProcedures('ANIMATE-IN-SUPER_TACKLE_ON_HOME');
			break;
		case 'n':
			processKabaddiProcedures('ANIMATE-IN-SUPER_TACKLE_ON_AWAY');
			break;
		case 'm':
			processKabaddiProcedures('POPULATE-FF-MATCHID');
			break;
		case 'Control_Shift_M':
			processKabaddiProcedures('POPULATE-LT-MATCHID');
			break;
		case 'Control_Shift_F':
			processKabaddiProcedures('POPULATE-LT-SCORELINE');
			break;
			
		case 'Shift_F':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF_FULL_PLAYER_SQUAD';
			processKabaddiProcedures('FF_FULL_PLAYER_SQUAD_GRAPHIC_OPTIONS');
			break;
		case 'Control_Shift_D'://DOUBLE_MATCH_ID
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF-DOUBLE_MATCH_PROMO';
			processKabaddiProcedures('FF-DOUBLE_MATCH_PROMO_GRAPHIC_OPTIONS');
			break;
		case 'Control_m':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF_MATCH_PROMO';
			processKabaddiProcedures('FF_MATCH_PROMO_GRAPHIC_OPTIONS');
			break;
		case 'Control_Shift_L':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-LT_MATCH_PROMO';
			processKabaddiProcedures('LT_MATCH_PROMO_GRAPHIC_OPTIONS');
			break;	
		case 's':
			processKabaddiProcedures('POPULATE-FF-SCORELINE');
			break;
		case 'Control_s':
			processKabaddiProcedures('POPULATE-FF-MATCHSTATS');
			break;
		case 'Shift_F7':
			processKabaddiProcedures('POPULATE-FF-SUBSTITUTES');
			break;
		case 'Shift_F8':
			processKabaddiProcedures('POPULATE-FF-TEAMANDSUBSTITUTES');
			break;
		case 'Alt_z':
			processKabaddiProcedures('POPULATE-TIMEOUT_CLOCK');
			break;
		case 'z':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-TODAY_TOP_PERFORMER';
			addItemsToList('TODAY_TOP_PERFORMER_GFX-OPTIONS',match_data);
			break;
		case 'Shift_Z':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-LT_TODAY_TOP_PERFORMER';
			addItemsToList('LT_TODAY_TOP_PERFORMER_GFX-OPTIONS',match_data);
			break;
		case 'l':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-LEADERBOARD';
			addItemsToList('LEADERBOARD_GFX-OPTIONS',match_data);
			break;
		case 'Shift_L':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-LT-LEADERBOARD';
			addItemsToList('LT_LEADERBOARD_GFX-OPTIONS',match_data);
			break;
		case 'Shift_M':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF-ORDER_OF_PLAY';
			addItemsToList('FF_ORDER_OF_PLAY-OPTIONS',null);
			break;
			
		case 'p':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF-POINTS_TABLE';
			addItemsToList('FF_POINTS_TABLE-OPTIONS',null);
			//processKabaddiProcedures('POPULATE-FF-POINTS_TABLE');
			break;
		case 'Control_p':
			switch ($('#selectedBroadcaster').val()) {
			case 'AKL':
				processKabaddiProcedures('POPULATE-MINI-POINTS_TABLE');
				break;
			default:
				$("#select_event_div").hide();
				$("#match_configuration").hide();
				$("#kabaddi_div").hide();
				which_gfx = 'POPULATE-MINI-POINTS_TABLE';
				addItemsToList('MINI_POINTS_TABLE-OPTIONS',null);
				break;
			}
			break;
		case 'Shift_P':
			switch ($('#selectedBroadcaster').val()) {
			case 'GIPKL': case 'UPKL': 
				$("#select_event_div").hide();
				$("#match_configuration").hide();
				$("#kabaddi_div").hide();
				which_gfx = 'POPULATE-MINI-AS_STANDING';
				addItemsToList('MINI-AS_STANDING-OPTIONS',null);
				break;
			case 'KCL': case 'AKL':
				processKabaddiProcedures('POPULATE-MINI-AS_STANDING');
				break;	
			}
			break;
			
		case 'q':
			switch ($('#selectedBroadcaster').val()) {
			case 'UPKL': case 'AKL':  case 'KCL':
				processKabaddiProcedures('POPULATE-FF-TEAMS');
				break;
			case 'GIPKL':
				$("#select_event_div").hide();
				$("#match_configuration").hide();
				$("#kabaddi_div").hide();
				which_gfx = 'POPULATE-FF-TEAMS';
				addItemsToList('FF_TEAMS-OPTIONS',null);
				break;
			}
			break;
		case 'Control_F7':
			processKabaddiProcedures('POPULATE-FF-DOUBLE_TEAMS');
			break;
		case 'Control_d':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF_HOME_PLAYERPROFILE';
			addItemsToList('HOME_TEAM_PLAYERPROFILE',match_data);
			break;
		case 'Control_e':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF_AWAY_PLAYERPROFILE';
			addItemsToList('AWAY_TEAM_PLAYERPROFILE',match_data);
			break;
		case 'Shift_T':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF_SQUAD';
			addItemsToList('FF_SQUAD-OPTION', match_data);
			break;
		case 'f': 
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF_TEAM_LINEUP';
			addItemsToList('FF_TEAM_LINEUP-OPTION', match_data);
			break;
		case 'Shift_R': 
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF_TEAM_SUB';
			addItemsToList('FF_TEAM_SUB-OPTION', match_data);
			break;	
		case 'Alt_k': //phase wise
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF_TEAM_SQUAD';
			processKabaddiProcedures('FF_TEAM_SQUAD-OPTION');
			break;
				
		case 'Control_f':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-FF_TACTICAL';
			addItemsToList('FF_TACTICAL_LINEUP-OPTION', match_data);
			break;
		case 'Alt_s'://PLAYER THIS SERIES STATS
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-THIS_SERIES_HOME';
			addItemsToList('THIS_SERIES_STATS_HOME',match_data);
			break;
		case 'Alt_a':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES';
			addItemsToList('THIS_SERIES_HAVING_SUPER_RAIDS_AND_TACKLES',match_data);
			break;
			
		case 'F6':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-BUGS_DB';
			processKabaddiProcedures('BUGS_DB_GRAPHIC_OPTIONS');
			break;
			
		case 'y':
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-SUPER_POINT';
			addItemsToList('SUPER_POINT-OPTIONS',match_data);
			break;		
		case 'F10'://NameSuper DB
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-NAMESUPER';
			processKabaddiProcedures('NAMESUPER_DB_GRAPHIC_OPTIONS');
			break;
		case 'F8'://NameSuper Home
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-NAMESUPER_PLAYER_HOME';
			addItemsToList('NAMESUPER_HOME',match_data);
			break;
		case 'Alt_F8'://NameSuper Away
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-NAMESUPER_PLAYER_AWAY';
			addItemsToList('NAMESUPER_AWAY',match_data);
			break;
		case 'Alt_F9'://Player In Match Tackle
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-PLAYER_TACKLE_IN_MATCH';
			addItemsToList('PLAYER_TACKLE_IN_MATCH',match_data);
			break;
		case 'Alt_F10'://Player In Match Raid
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-PLAYER_RAID_IN_MATCH';
			addItemsToList('PLAYER_RAID_IN_MATCH',match_data);
			break;
		case 'Alt_F11'://Player In Match All Rounder
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH';
			addItemsToList('PLAYER_ALL_ROUND_IN_MATCH',match_data);
			break;
		case 'Control_Shift_E': //Lt Excel
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			processKabaddiProcedures('EXCEL_LT_GRAPHICS_OPTION');
			break;
		case 'Control_Shift_V'://Card
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-NAMESUPER-CARD';
			addItemsToList('NAMESUPER-CARD-OPTIONS',match_data);
			addItemsToList('POPULATE-PLAYER',match_data);
			break;
		case 'F12': //'123 - NAMESUPER STAFF'
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-STAFF';
			home_team = match_data.homeTeamId;
			away_team = match_data.awayTeamId;
			home_team_name = match_data.homeTeam.teamName4;
			away_team_name = match_data.awayTeam.teamName4;
			processKabaddiProcedures('STAFF_GRAPHICS-OPTIONS');
			break;
		case 'Control_Shift_A'://Subs
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-SUB';
			addItemsToList('SUBSTITUTE_OPTION',match_data);
			break;
		case 'Shift_A'://Subs
			$("#select_event_div").hide();
			$("#match_configuration").hide();
			$("#kabaddi_div").hide();
			which_gfx = 'POPULATE-L3-SUB_BUG';
			addItemsToList('SUBSTITUTE_BUG_OPTION',match_data);
			break;			
		}
		
		break;
	}
}
function processUserSelection(whichInput)
{	
	var error_msg = '';
	switch ($(whichInput).attr('name')) {
	case 'audioOnOrOff':
		processKabaddiProcedures('TURN_ON_OR_OFF_AUDIO');
		break;
	case 'apiOnOrOff':
		processKabaddiProcedures('TURN_ON_OR_OFF_API');
		break;	
	case 'selectedPreview':
		preview = document.getElementById('selectedPreview').value 
		break;
	case 'select_configuration_file':
		processKabaddiProcedures('GET-CONFIG-DATA');
		break;
	case 'load_scene_btn':
		/*if(checkEmpty($('#vizIPAddress'),'IP Address Blank') == false
			|| checkEmpty($('#vizPortNumber'),'Port Number Blank') == false) {
			return false;
		}*/
	  	document.initialise_form.submit();
		break;
	case 'cancel_match_setup_btn':
		document.setup_form.method = 'post';
		document.setup_form.action = 'setup_to_match';
	   	document.setup_form.submit();
		break;
	case 'matchFileName':
		if(document.getElementById('matchFileName').value) {
			document.getElementById('matchFileName').value = 
				document.getElementById('matchFileName').value.replace('.json','') + '.json';
		}
		break;
	case 'homePlayers': case 'awayPlayers': case 'homeSubstitutes': case 'awaySubstitutes':
		$('#selected_player_id').val(whichInput.value);
		processKabaddiProcedures('POPULATE-RAIDER');
		break;
	case 'selectTeam':
		addItemsToList('POPULATE-PLAYER',match_data);
		break;
	case 'load_match_btn':
		processWaitingButtonSpinner('START_WAIT_TIMER');
		processKabaddiProcedures('LOAD_MATCH',$('#select_kabaddi_matches option:selected'));
		break;
	case 'cancel_graphics_btn':
		$('#select_graphic_options_div').empty();
		document.getElementById('select_graphic_options_div').style.display = 'none';
		$("#select_event_div").show();
		$("#match_configuration").show();
		$("#kabaddi_div").show();
		break;
		
	case 'change_sub_btn':
		processKabaddiProcedures('CHANGE_ON_SUBS');
		break;
		
	case 'populate_playofftree_btn':
		processKabaddiProcedures('POPULATE-PLAYOFFTREE');
		break;
	case 'populate_infobar_ident_btn':
		processKabaddiProcedures('POPULATE-INFOBAR-IDENT');
		break;
	case 'populate_infobar_ident_data_btn':
		processKabaddiProcedures('POPULATE-INFOBAR-IDENT_DATA');
		break;
	case 'populate_infobar_h2h_btn': 
		processKabaddiProcedures('POPULATE-INFOBAR-H2H');
		break;
	case 'populate_infobar_h2h_top_btn':
		processKabaddiProcedures('POPULATE-INFOBAR-H2H_TOP');
		break;
	case 'populate_infobar_ft_btn':
		processKabaddiProcedures('POPULATE-INFOBAR-FREETEXT');
		break;
		
	case 'populate_home_time_out_btn':
		processKabaddiProcedures('POPULATE-INFOBAR-HOME_TIME_OUT');
		break;
	case 'populate_away_time_out_btn':
		processKabaddiProcedures('POPULATE-INFOBAR-AWAY_TIME_OUT');
		break;
		
	case 'populate_home_defender_btn':
		processKabaddiProcedures('POPULATE-INFOBAR-HOME_DEFENDER');
		break;
	case'populate_team_standings_btn':
		processKabaddiProcedures('POPULATE-INFOBAR-TEAM_STANDINGS');
		break;
	case 'populate_away_defender_btn':
		processKabaddiProcedures('POPULATE-INFOBAR-AWAY_DEFENDER');
		break;
		
	case 'populate_infobar_pb_btn':
		switch ($(whichInput).attr('name')){
			case 'populate_infobar_pb_btn':
				processKabaddiProcedures('POPULATE-INFOBAR-PB');
				break;
		}
		$('#select_graphic_options_div').empty();
		document.getElementById('select_graphic_options_div').style.display = 'none';
		$("#select_event_div").show();
		$("#match_configuration").show();
		$("#kabaddi_div").show();
		break;
	
	case 'populate_ff_points_table_btn':
		processKabaddiProcedures('POPULATE-FF-POINTS_TABLE');
		break;
	case 'populate_ff_order_of_play_btn':
		processKabaddiProcedures('POPULATE-FF-ORDER_OF_PLAY');
		break;	
	
	case 'populate_mini_points_table_btn':
		processKabaddiProcedures('POPULATE-MINI-POINTS_TABLE');
		break;
	case 'populate_mini_as_standing_btn':
		processKabaddiProcedures('POPULATE-MINI-AS_STANDING');
		break;
	case 'populate_ff_teams_btn':
		processKabaddiProcedures('POPULATE-FF-TEAMS');
		break;
	
	case 'populate_staff_btn':
		processKabaddiProcedures('POPULATE-L3-STAFF');
		break;
	case 'populate_lt_match_promo_btn':
		processKabaddiProcedures('POPULATE-LT_MATCH_PROMO');
		break;
	case 'populate_ff_full_player_squad_btn':
		processKabaddiProcedures('POPULATE-FF_FULL_PLAYER_SQUAD');
		break;
	case 'populate_ff_match_promo_btn':
		processKabaddiProcedures('POPULATE-FF_MATCH_PROMO');
		break;
	case 'populate_ff_double_match_promo_btn':
		processKabaddiProcedures('POPULATE-FF-DOUBLE_MATCH_PROMO');
		break;
	case 'populate_ff_home_pp_btn':
		processKabaddiProcedures('POPULATE-FF_HOME_PLAYERPROFILE');
		break;
	case 'populate_ff_away_pp_btn':
		processKabaddiProcedures('POPULATE-FF_AWAY_PLAYERPROFILE');
		break;
	case 'populate_squad_btn':
		processKabaddiProcedures('POPULATE-FF_SQUAD');
		break;
	case 'populate_ff_tactical_btn':
		processKabaddiProcedures('POPULATE-FF_TACTICAL');
		break;
	case 'populate_ff_team_sub_btn':
		processKabaddiProcedures('POPULATE-FF_TEAM_SUB');
		break;
	case 'populate_ff_team_lineup_btn':
		processKabaddiProcedures('POPULATE-FF_TEAM_LINEUP');
		break;
	case 'populate_ff_team_squad_btn':
		processKabaddiProcedures('POPULATE-FF_TEAM_SQUAD');
		break;
	case'populate_lt_graphics':
		processKabaddiProcedures('POPULATE-LT_GRAPHICS');
		break;
	case 'populate_bugs_btn':
		processKabaddiProcedures('POPULATE-BUGS_DB');
		break;
	case 'populate_namesuper_btn':
		processKabaddiProcedures('POPULATE-L3-NAMESUPER');
		break;
	case 'populate_namesuper_home_btn':
		processKabaddiProcedures('POPULATE-L3-NAMESUPER_PLAYER_HOME');
		break;
	case 'populate_namesuper_away_btn':
		processKabaddiProcedures('POPULATE-L3-NAMESUPER_PLAYER_AWAY');
		break;
	case 'populate_namesuper_card_btn':
		processKabaddiProcedures('POPULATE-L3-NAMESUPER-CARD');
		break;
	case 'populate_thisseries_stats_home_btn':
		processKabaddiProcedures('POPULATE-L3-THIS_SERIES_HOME');
		break;
	case 'populate_series_having_raids_tackles_btn':
		processKabaddiProcedures('POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES');
		break;
	case 'populate_super_point_btn':
		processKabaddiProcedures('POPULATE-L3-SUPER_POINT');
		break;
	case 'populate_sub_btn':
		processKabaddiProcedures('POPULATE-L3-SUB');
		break;
	case 'populate_sub_bug_btn':
		processKabaddiProcedures('POPULATE-L3-SUB_BUG');
		break;
	case 'populate_player_tackle_btn':
		processKabaddiProcedures('POPULATE-L3-PLAYER_TACKLE_IN_MATCH');
		break;
	case 'populate_player_raid_btn':
		processKabaddiProcedures('POPULATE-L3-PLAYER_RAID_IN_MATCH');
		break;
	case 'populate_player_allRound_btn':
		processKabaddiProcedures('POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH');
		break;
	case 'populate_leaderboard_btn':
		processKabaddiProcedures('POPULATE-LEADERBOARD');
		break;	
	case "populate_player_lastFiveRaid_btn":
		processKabaddiProcedures('POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH');
	    break;
	case 'populate_lt_leaderboard_btn':
		processKabaddiProcedures('POPULATE-LT-LEADERBOARD');
		break;
	case 'populate_top_performer_btn':
		processKabaddiProcedures('POPULATE-TODAY_TOP_PERFORMER');
		break;
	case 'populate_lt_top_performer_btn':
		processKabaddiProcedures('POPULATE-LT_TODAY_TOP_PERFORMER');
		break;
	}
}
function processKabaddiProcedures(whatToProcess, whichInput)
{
	var value_to_process; 
	
	switch(whatToProcess) {
	case 'GET-CONFIG-DATA':
		value_to_process = $('#select_configuration_file option:selected').val();
		break;
	case 'TURN_ON_OR_OFF_AUDIO':
		value_to_process = $('#audioOnOrOff').is(":checked");
		break;
	case 'TURN_ON_OR_OFF_API':
		value_to_process = $('#apiOnOrOff').is(":checked");
		break;	
	case 'SWAP_DATA':
		alert('values are swaped');
		break;	
		
	case 'READ-MATCH-AND-POPULATE':
		if(match_data == null){
			return false;
		}
		value_to_process = $('#matchFileTimeStamp').val();
		break;
	case 'LOAD_MATCH':
		value_to_process = whichInput.val();
		//alert(value_to_process);
		break;

	case 'POPULATE-SCOREBUG':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL':  case 'KCL':
			value_to_process = '/Default/Overlays';
			break;
		}
		break;
	case'POPULATE-INFOBAR-TEAM_STANDINGS':
	switch ($('#selectedBroadcaster').val()) {
		case 'AKL':
			value_to_process = $('#selectTeam option:selected').val(); 
			break;
		}
	break;
	case 'POPULATE-INFOBAR-HOME_TIME_OUT': case 'POPULATE-INFOBAR-AWAY_TIME_OUT': case 'POPULATE-INFOBAR-HOME_DEFENDER': 
	case 'POPULATE-INFOBAR-AWAY_DEFENDER':case "POPULATE-INFOBAR-AWAY_TIME_OUT":
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = $('#selectPlayer option:selected').val() + ',' + $('#selectPhoto option:selected').val(); 
			break;
		}
		break;
	case 'POPULATE-INFOBAR-H2H': case 'POPULATE-INFOBAR-PB': case 'POPULATE-INFOBAR-FREETEXT': case 'POPULATE-INFOBAR-H2H_TOP':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = $('#selectH2HInfo option:selected').val();
			break;
		}
		break;
	case 'POPULATE-INFOBAR-IDENT': case 'POPULATE-INFOBAR-IDENT_DATA':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = $('#selectIdentInfo option:selected').val();
			break;
		}
		break;
		
	case 'POPULATE-RAIDER':
		value_to_process = $('#selected_player_id').val();
		break;
	case 'POPULATE-LEADERBOARD':
		value_to_process = '/Default/FullFrames' + ',' + $('#selectType option:selected').val() + ',' + $('#selectGfx option:selected').val() + ',' + 
			$('#selecttyp option:selected').val();
		break;
	case 'POPULATE-TODAY_TOP_PERFORMER':
		value_to_process = '/Default/FullFrames' + ',' + $('#selectType option:selected').val() + ',' + $('#selectGfx option:selected').val();
		break;
	case 'POPULATE-LT-LEADERBOARD':
		value_to_process = '/Default/Overlays' + ',' + $('#selectType option:selected').val() + ',' + $('#selecttyp option:selected').val();
		break;
	case 'POPULATE-LT_TODAY_TOP_PERFORMER':
		value_to_process = '/Default/Overlays' + ',' + $('#selectType option:selected').val();
		break;	
		
	case 'POPULATE-FF-ORDER_OF_PLAY':
		switch ($('#selectedBroadcaster').val()) {
		case 'GIPKL':
			value_to_process = '/Default/FullFrames' + ',' + $('#selectDays option:selected').val() + ',' + $('#selectPoints option:selected').val()
							+ ',' + $('#selectHeader option:selected').val();
			break;
		}
		break;
		
	case 'POPULATE-FF-POINTS_TABLE':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'KCL':
			//value_to_process = '/Default/FullFrames' + ',' + 'Highlight';
			value_to_process = '/Default/FullFrames' + ',' + $('#selectPoints option:selected').val();
			break;
		case 'GIPKL':
			value_to_process = '/Default/FullFrames' + ',' + $('#selectPoints option:selected').val() + ',' + $('#selectCatogary option:selected').val();
			break;
		}
		break;
	case 'POPULATE-MINI-POINTS_TABLE':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'KCL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectPoints option:selected').val();
			break;
		case 'GIPKL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectPoints option:selected').val() + ',' + $('#selectCatogary option:selected').val();
			break;
		}
		break;
	case 'POPULATE-MINI-AS_STANDING':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'KCL':
			value_to_process = '/Default/Overlays' + ',' + 6;
			break;
		case 'GIPKL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectPoints option:selected').val() + ',' + $('#selectCatogary option:selected').val();
			break;
		}
		break;	
	case 'POPULATE-FF-TEAMS':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'KCL':
			value_to_process = '/Default/FullFrames';
			break;
		case 'GIPKL':
			value_to_process = '/Default/FullFrames' + ',' + $('#selectCatogary option:selected').val();
			break;
		}
		break;
	case 'POPULATE-PLAYOFFTREE':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/FullFrames' + ',' + $('#selectCatInfo option:selected').val();
			break;
		}
		break;	
	case 'POPULATE-FF-MATCHID': case 'POPULATE-FF-SCORELINE': case 'POPULATE-FF-MATCHSTATS':
	case 'POPULATE-FF-DOUBLE_TEAMS': case "POPULATE-FF-SUBSTITUTES": case 'POPULATE-FF-TEAMANDSUBSTITUTES':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/FullFrames';
			break;
		}
		break;
		
	case "POPULATE-LT-MATCHID": case "POPULATE-LT-SCORELINE":
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/Overlays';
			break;
		}
		break;
	case 'POPULATE-LT_MATCH_PROMO':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectMatchPromo option:selected').val() + ',' + $('#selectType option:selected').val();
			break;
		}
		break;
	case 'POPULATE-FF_FULL_PLAYER_SQUAD':
		switch ($('#selectedBroadcaster').val()) {
		case 'GIPKL':
			value_to_process = '/Default/FullFrames' + ',' + $('#selectTeam option:selected').val();
			break;
		}
		break;
	case'POPULATE-FF-DOUBLE_MATCH_PROMO':
	switch ($('#selectedBroadcaster').val()) {
		case 'AKL':
			value_to_process = '/Default/FullFrames' + ',' + $('#selectDoubleID option:selected').val();
			break;
		}
		break;
	case 'POPULATE-FF_MATCH_PROMO':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/FullFrames' + ',' + $('#selectMatchPromo option:selected').val() + ','+$('#selectType option:selected').val();
			break;
		}
		break;
	case 'POPULATE-FF_TACTICAL':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/Tactical' + ',' + $('#selectTeam option:selected').val();
			break;
		}
		break;
	case 'POPULATE-FF_TEAM_LINEUP': case 'POPULATE-FF_SQUAD': case 'POPULATE-FF_TEAM_SQUAD': 
	case 'POPULATE-FF_TEAM_SUB':
		switch ($('#selectedBroadcaster').val()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/FullFrames' + ',' + $('#selectTeam option:selected').val();
			break;
		}
		break;
	case 'POPULATE-FF_HOME_PLAYERPROFILE': case 'POPULATE-FF_AWAY_PLAYERPROFILE':
		switch ($('#selectedBroadcaster').val().toUpperCase()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/FullFrames' + ',' + $('#selectProfile option:selected').val() + ',' + $('#selectMatch option:selected').val()
				+ ',' + $('#selectRole option:selected').val() + ',' + $('#selecttyp option:selected').val() + ',' + $('#selectphoto option:selected').val();
			//alert(value_to_process)
			break;
		}
		break;
	case 'POPULATE-BUGS_DB':
		switch ($('#selectedBroadcaster').val().toUpperCase()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectBugs').val();	
			break;			
		}
		break;
	case'POPULATE-LT_GRAPHICS':
		switch ($('#selectedBroadcaster').val().toUpperCase()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/Overlays'+','+$('#selectGraphics').val() ;	
			break;			
		}
		break;
	case 'POPULATE-L3-NAMESUPER':
		switch ($('#selectedBroadcaster').val().toUpperCase()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectNameSuper option:selected').val();
			//alert(value_to_process)
			break;
		}
		break;
	case 'POPULATE-L3-NAMESUPER_PLAYER_HOME': case 'POPULATE-L3-NAMESUPER_PLAYER_AWAY':	
		switch ($('#selectedBroadcaster').val().toUpperCase()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectPlayer option:selected').val() + ',' + $('#selectData option:selected').val() + ',' + $('#selectPhoto option:selected').val();
			break;
		}
		break;
	case 'POPULATE-L3-NAMESUPER-CARD':
		switch ($('#selectedBroadcaster').val()) {
			case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
				value_to_process = '/Default/Overlays' + ',' + $('#selectTeam option:selected').val() + ',' + 
				$('#selectCaptainWicketKeeper option:selected').val() + ',' + $('#selectPlayer option:selected').val() + ',' + $('#selectPhoto option:selected').val();
				break;
		}
		break;
	case 'POPULATE-L3-STAFF':
		switch ($('#selectedBroadcaster').val()) {
			case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
				value_to_process = '/Default/Overlays' + ',' + $('#selectStaff option:selected').val() + ',' + 
				$('#selectCaptainWicketKeeper option:selected').val();
				break;
		}
		break;	
	case 'POPULATE-L3-THIS_SERIES_HOME': case 'POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES':
		switch ($('#selectedBroadcaster').val().toUpperCase()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectPlayer option:selected').val() + ',' + $('#selectData option:selected').val()+ ',' + $('#selectPhoto option:selected').val()
			+ ',' + $('#selecttyp option:selected').val();
			break;
		}
		break;
	case 'POPULATE-L3-SUPER_POINT':
		switch ($('#selectedBroadcaster').val().toUpperCase()) {
		case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectPlayer option:selected').val() + ',' + $('#selectData option:selected').val() + ',' + $('#selectPhoto option:selected').val();
			break;
		}
		break;
	case "POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH":
		switch ($('#selectedBroadcaster').val().toUpperCase()) {
			case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
				value_to_process = '/Default/Overlays' + ',' + $('#selectPlayer option:selected').val() + ',' + $('#selectPhoto option:selected').val();
				break;
			}
			break;
	case 'POPULATE-L3-PLAYER_TACKLE_IN_MATCH': case 'POPULATE-L3-PLAYER_RAID_IN_MATCH': case 'POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH':  
		switch ($('#selectedBroadcaster').val().toUpperCase()) {
		 case 'UPKL': case 'AKL': case 'KCL': case 'GIPKL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectPlayer option:selected').val() +','+ $('#selectData option:selected').val() + ',' + $('#selectPhoto option:selected').val();
			break;
		}
		break;
	case 'POPULATE-L3-SUB': case 'POPULATE-L3-SUB_BUG':
		switch ($('#selectedBroadcaster').val().toUpperCase()) {
		 case 'UPKL': case 'AKL': case 'KCL': case 'GIPKL':
			value_to_process = '/Default/Overlays' + ',' + $('#selectPlayer option:selected').val() +','+ $('#selectSubPlayer option:selected').val();
			
			switch(whatToProcess){
			case 'POPULATE-L3-SUB_BUG':
				switch ($('#selectedBroadcaster').val().toUpperCase()){
				case 'KCL':
					value_to_process = value_to_process + ',' + $('#selectPhoto option:selected').val();
					break;
				}
				break;
			}
			break;
		}
		break;
	
	}

	$.ajax({    
        type : 'Get',     
        url : 'processKabaddiProcedures.html',     
        data : 'whatToProcess=' + whatToProcess + '&valueToProcess=' + value_to_process, 
        dataType : 'json',
        success : function(data) {
			match_data = data;
        	switch(whatToProcess) {
			case 'GET-CONFIG-DATA':
				initialiseForm('UPDATE-CONFIG',data);
				break;
			case 'READ-MATCH-AND-POPULATE':
				if(data){
					if($('#matchFileTimeStamp').val() != data.matchFileTimeStamp) {
						document.getElementById('matchFileTimeStamp').value = data.matchFileTimeStamp;
						match_data = data;
					}
					addItemsToList('LOAD_EVENTS',data);
					if(data.clock) {
						if(document.getElementById('match_time_hdr')) {
							document.getElementById('match_time_hdr').innerHTML = 'MATCH TIME : ' + 
								millisToMinutesAndSeconds(data.clock.matchTotalMilliSeconds);
						}
					}
				}
				break;
			case 'LOAD_MATCH':
				match_data = data;
				addItemsToList('LOAD_EVENTS',data);
				processKabaddiProcedures('READ-MATCH-AND-POPULATE',null);
				document.getElementById('kabaddi_div').style.display = '';
				document.getElementById('select_event_div').style.display = '';
				//setInterval(displayMatchTime, 500);
				break;
			case 'RE_READ_API_PLAYER_DATA':
				alert('DATA UPDATED');
				break;
			case 'RE_READ':
				alert('DATA LOADED');
				match_data = data;
				addItemsToList('LOAD_EVENTS',data);
				processKabaddiProcedures('READ-MATCH-AND-POPULATE',null);
				document.getElementById('kabaddi_div').style.display = '';
				document.getElementById('select_event_div').style.display = '';
				break;
			case 'READ-PREVIEW':
				processModalPopUp('VIEW-PREVIEW','PREVIEW',data);
				break;
					
        	case 'POPULATE-INFOBAR-IDENT': case 'POPULATE-SCOREBUG': case 'POPULATE-LT_MATCH_PROMO': case 'POPULATE-PLAYOFFTREE':
        	case 'POPULATE-PHASE':
        	//case "POPULATE-INFOBAR-HOME_TIME_OUT": case "POPULATE-INFOBAR-AWAY_TIME_OUT": case "POPULATE-RAIDER_STATS": case "POPULATE-INFOBAR-HOME_DEFENDER": 
        	//case"POPULATE-INFOBAR-AWAY_DEFENDER": case "POPULATE-INFOBAR-H2H": case "POPULATE-INFOBAR-PB": case 'POPULATE-INFOBAR-FREETEXT':
        		if(confirm('Animate In?') == true){
					switch(whatToProcess){
					case 'POPULATE-PHASE':
						processKabaddiProcedures('ANIMATE-IN-PHASE');		
						break;
					case 'POPULATE-INFOBAR-IDENT':
						processKabaddiProcedures('ANIMATE-IN-IDENT');		
						break;
					case 'POPULATE-SCOREBUG':
						processKabaddiProcedures('ANIMATE-IN-SCOREBUG');		
						break;
					case 'POPULATE-PLAYOFFTREE':
						processKabaddiProcedures('ANIMATE-IN-PLAYOFFTREE');		
						break;	
					case 'POPULATE-LT_MATCH_PROMO':
						processKabaddiProcedures('ANIMATE-IN-LT_MATCH_PROMO');		
						break;
					case "POPULATE-INFOBAR-H2H":
						processKabaddiProcedures('ANIMATE-IN-INFOBAR-H2H');		
						break;
					case "POPULATE-INFOBAR-PB":
						processKabaddiProcedures('ANIMATE-IN-INFOBAR-PB');		
						break;
					case 'POPULATE-INFOBAR-FREETEXT':
						processKabaddiProcedures('ANIMATE-IN-INFOBAR-FREETEXT');		
						break;
					case'POPULATE-INFOBAR-TEAM_STANDINGS':
						processKabaddiProcedures('ANIMATE-IN-INFOBAR-STANDINGS');
						break;
					case "POPULATE-INFOBAR-HOME_DEFENDER": case "POPULATE-INFOBAR-AWAY_DEFENDER":
						processKabaddiProcedures('ANIMATE-IN-INFOBAR-DEFENDER');		
						break;
					case "POPULATE-INFOBAR-HOME_TIME_OUT":
						processKabaddiProcedures('ANIMATE-IN-INFOBAR-HOME_TIME_OUT');		
						break;
					case "POPULATE-INFOBAR-AWAY_TIME_OUT":
						processKabaddiProcedures('ANIMATE-IN-INFOBAR-AWAY_TIME_OUT');		
						break;
					case "POPULATE-RAIDER_STATS":
						processKabaddiProcedures('ANIMATE-RAIDER_STATS');	
						break;
					}
				}else {
					processKabaddiProcedures('CANCEL_GFX');
			        processUserSelection($('#cancel_graphics_btn').attr('value', 'cancel_graphics_btn'));
			    }
				break;
				
			case 'FF_FULL_PLAYER_SQUAD_GRAPHIC_OPTIONS':
				addItemsToList('FF_FULL_PLAYER_SQUAD-OPTIONS',data);
				break;
			case 'FF-DOUBLE_MATCH_PROMO_GRAPHIC_OPTIONS':
				addItemsToList('FF-DOUBLE_MATCH_PROMO-OPTIONS',data);
				break;
			case 'FF_MATCH_PROMO_GRAPHIC_OPTIONS':
				addItemsToList('FF_MATCH_PROMO-OPTIONS',data);
				break;
			case 'LT_MATCH_PROMO_GRAPHIC_OPTIONS':
				addItemsToList('LT_MATCH_PROMO-OPTIONS',data);
				break;
			case 'INFOBAR_FREETEXT_GRAPHICS-OPTIONS':
				addItemsToList('INFOBAR_FREETEXT-OPTIONS',data);
				break;
			case 'BUGS_DB_GRAPHIC_OPTIONS':
				addItemsToList('BUGS-OPTIONS',data);
				break;
			case 'FF_TEAM_SQUAD-OPTION':
				addItemsToList('FF_TEAM_SQUAD-OPTION', data);
				break;	
			case 'NAMESUPER_DB_GRAPHIC_OPTIONS':
				addItemsToList('NAMESUPER-OPTIONS',data);
				break;
			case 'EXCEL_LT_GRAPHICS_OPTION':
				addItemsToList('EXCEL_LT_GRAPHICS-OPTIONS',data);
				break;
			case 'STAFF_GRAPHICS-OPTIONS':
				addItemsToList('STAFF-OPTIONS',data);
				break;	
			case 'LEADER_BOARD_GFX_DEFENDER-OPTIONS':
				addItemsToList('LEADER_BOARD_DEFENDER-OPTIONS',data);
				break;
				
			case 'POPULATE-FF-MATCHID': case 'POPULATE-FF-SCORELINE': case 'POPULATE-FF-MATCHSTATS': case 'POPULATE-LEADERBOARD':  case 'POPULATE-TODAY_TOP_PERFORMER':
			case 'POPULATE-FF-TEAMS': case 'POPULATE-FF_MATCH_PROMO': case 'POPULATE-FF-DOUBLE_MATCH_PROMO': case 'POPULATE-FF_HOME_PLAYERPROFILE': case 'POPULATE-FF_AWAY_PLAYERPROFILE': 
			case 'POPULATE-FF_TEAM_LINEUP': case 'POPULATE-FF-DOUBLE_TEAMS': case 'POPULATE-FF_SQUAD': case 'POPULATE-FF-POINTS_TABLE': case "POPULATE-FF-SUBSTITUTES":
			case 'POPULATE-BUGS_DB': case 'POPULATE-FF-ORDER_OF_PLAY': case 'POPULATE-FF_FULL_PLAYER_SQUAD': case 'POPULATE-FF_TACTICAL': case 'POPULATE-FF-TEAMANDSUBSTITUTES':
			case 'POPULATE-FF_TEAM_SQUAD': case 'POPULATE-FF_TEAM_SUB': case 'POPULATE-TIMEOUT_CLOCK':
				which_gfx = whatToProcess;
				switch ($('#selectedPreview').val()) {
				case 'WITH':
					setTimeout(() => {processKabaddiProcedures('READ-PREVIEW');}, 2500);
					break;
				case 'NORMAL':
					setTimeout(() => {''}, 2500);
					if(confirm('Animate In?') == true){
						switch(which_gfx){
						//FF
						case 'POPULATE-BUGS_DB':
							processKabaddiProcedures('ANIMATE-IN-BUGS_DB');
							break;
						case 'POPULATE-TIMEOUT_CLOCK':
							processKabaddiProcedures('ANIMATE-IN-TIMEOUT_CLOCK');
							break;
						case 'POPULATE-FF-POINTS_TABLE':
							processKabaddiProcedures('ANIMATE-IN-POINTS_TABLE');
							break;
						case 'POPULATE-FF-ORDER_OF_PLAY':
							processKabaddiProcedures('ANIMATE-IN-ORDER_OF_PLAY');
							break;
						case 'POPULATE-LEADERBOARD': 
							processKabaddiProcedures('ANIMATE-IN-LEADERBOARD');	
							break;
						case 'POPULATE-TODAY_TOP_PERFORMER':
							processKabaddiProcedures('ANIMATE-IN-TODAY_TOP_PERFORMER');	
							break;
						case 'POPULATE-FF-MATCHID':
							processKabaddiProcedures('ANIMATE-IN-FF_MATCHID');		
							break;
						case 'POPULATE-FF-SCORELINE':
							processKabaddiProcedures('ANIMATE-IN-FF_SCORELINE');		
							break;
						case 'POPULATE-FF-MATCHSTATS':
							processKabaddiProcedures('ANIMATE-IN-FF_MATCHSTATS');		
							break;
						case 'POPULATE-FF-TEAMS':
							processKabaddiProcedures('ANIMATE-IN-FF_TEAMS');		
							break;
						case 'POPULATE-FF_HOME_PLAYERPROFILE':
							processKabaddiProcedures('ANIMATE-IN-FF_HOME_PLAYERPROFILE');
							break;
						case 'POPULATE-FF_AWAY_PLAYERPROFILE':
							processKabaddiProcedures('ANIMATE-IN-FF_AWAY_PLAYERPROFILE');
							break;
						case 'POPULATE-FF_TEAM_SQUAD':
							processKabaddiProcedures('ANIMATE-IN-FF_TEAM_SQUAD');
							break;
						case 'POPULATE-FF_TEAM_SUB':
							processKabaddiProcedures('ANIMATE-IN-FF_TEAM_SUB');
							break;
						case 'POPULATE-FF_TEAM_LINEUP':
							processKabaddiProcedures('ANIMATE-IN-FF_TEAM_LINEUP');
							break;
						case 'POPULATE-FF_FULL_PLAYER_SQUAD':
							processKabaddiProcedures('ANIMATE-IN-FF_FULL_PLAYER_SQUAD');
							break;
						case 'POPULATE-FF_TACTICAL':
							processKabaddiProcedures('ANIMATE-IN-FF_TACTICAL');
							break;
						case 'POPULATE-FF_MATCH_PROMO':
							processKabaddiProcedures('ANIMATE-IN-FF_MATCH_PROMO');
							/*$('#select_graphic_options_div').empty();
							document.getElementById('select_graphic_options_div').style.display = 'none';
							$("#select_event_div").show();
							$("#match_configuration").show();
							$("#kabaddi_div").show();*/
							break;
						case 'POPULATE-FF-DOUBLE_MATCH_PROMO':
							processKabaddiProcedures('ANIMATE-IN-FF-DOUBLE_MATCH_PROMO');
							break;
						case 'POPULATE-FF-DOUBLE_TEAMS':
							processKabaddiProcedures('ANIMATE-IN-FF_DOUBLE_TEAMS');	
							break;
						case 'POPULATE-FF_SQUAD':
							processKabaddiProcedures('ANIMATE-IN-FF_SQUAD');
							break;
						case 'POPULATE-FF-TEAMANDSUBSTITUTES':
							processKabaddiProcedures('ANIMATE-IN-FF_TEAMANDSUBSTITUTES');
							break;
						case "POPULATE-FF-SUBSTITUTES":
							processKabaddiProcedures('ANIMATE-IN-FF_SUBSTITUTES');
							break;
						}
					}
					break;
				}
				break;
			
			case 'POPULATE-L3-NAMESUPER': case 'POPULATE-L3-NAMESUPER_PLAYER_HOME': case 'POPULATE-L3-NAMESUPER_PLAYER_AWAY': case 'POPULATE-LT-LEADERBOARD': case 'POPULATE-LT_TODAY_TOP_PERFORMER':
			case 'POPULATE-L3-PLAYER_TACKLE_IN_MATCH': case 'POPULATE-L3-PLAYER_RAID_IN_MATCH': case 'POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH':
			case 'POPULATE-LT_GRAPHICS': case 'POPULATE-FF_HOME_PLAYERPROFILE': case 'POPULATE-FF_AWAY_PLAYERPROFILE': case 'POPULATE-L3-THIS_SERIES_HOME':
			case "POPULATE-LT-MATCHID": case 'POPULATE-L3-NAMESUPER-CARD': case "POPULATE-LT-SCORELINE": case 'POPULATE-L3-STAFF': case "POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH":
			case 'POPULATE-L3-SUPER_POINT': case 'POPULATE-L3-SUB': case 'POPULATE-MINI-POINTS_TABLE': case 'POPULATE-MINI-AS_STANDING': case 'POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES':
			case 'POPULATE-L3-SUB_BUG':
				which_gfx = whatToProcess;
				switch ($('#selectedPreview').val()) {
				case 'WITH':
					setTimeout(() => {processKabaddiProcedures('READ-PREVIEW');}, 1000);
					break;
				case 'NORMAL':
					setTimeout(() => {''}, 1000);
					if(confirm('Animate In?') == true){
						switch(which_gfx){
						//LT
						case 'POPULATE-L3-SUB':
							processKabaddiProcedures('ANIMATE-IN-LT_SUB');
							break;
						case 'POPULATE-L3-SUB_BUG':
							processKabaddiProcedures('ANIMATE-IN-SUB_BUG');
							break;
						case 'POPULATE-LT_TODAY_TOP_PERFORMER':
							processKabaddiProcedures('ANIMATE-IN-LT_TODAY_TOP_PERFORMER');
							break;
						case 'POPULATE-LT-LEADERBOARD':
							processKabaddiProcedures('ANIMATE-IN-LT-LEADERBOARD');
							break;
						case "POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH":
							processKabaddiProcedures('ANIMATE-IN-PLAYER_LAST_FIVE_RAID_IN_MATCH');
							break;
						case 'POPULATE-L3-STAFF':
							processKabaddiProcedures('ANIMATE-LT-STAFF');
							break;
						case "POPULATE-LT-SCORELINE":
							processKabaddiProcedures('ANIMATE-LT-SCORELINE');
							break;
						case "POPULATE-LT-MATCHID":
							processKabaddiProcedures('ANIMATE-LT-MATCHID');
							break;
						case 'POPULATE-MINI-POINTS_TABLE': 
							processKabaddiProcedures('ANIMATE-MINI-POINTS_TABLE');
							break;
						case 'POPULATE-MINI-AS_STANDING':
							processKabaddiProcedures('ANIMATE-MINI-AS_STANDING');
							break;
						case 'POPULATE-LT_GRAPHICS':
							processKabaddiProcedures('ANIMATE-LT_GRAPHICS');
							break;
						case 'POPULATE-L3-THIS_SERIES_HOME':
							processKabaddiProcedures('ANIMATE-IN-THIS_SERIES_STATS_HOME');
							break; 
						case 'POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES':
							processKabaddiProcedures('ANIMATE-IN-THIS_SERIES_SUPER_RAIDS_TACKLES');
							break;
						case 'POPULATE-L3-SUPER_POINT':
							processKabaddiProcedures('ANIMATE-IN-SUPER_POINT');
							break;
						case 'POPULATE-L3-NAMESUPER':
							processKabaddiProcedures('ANIMATE-IN-NAMESUPER');
							break;
						case 'POPULATE-L3-NAMESUPER_PLAYER_HOME':
							processKabaddiProcedures('ANIMATE-IN-NAMESUPER_PLAYER_HOME');
							break;
						case 'POPULATE-L3-NAMESUPER_PLAYER_AWAY':
							processKabaddiProcedures('ANIMATE-IN-NAMESUPER_PLAYER_AWAY');
							break;
						case 'POPULATE-L3-NAMESUPER-CARD':
							processKabaddiProcedures('ANIMATE-IN-NAMESUPER_CARD');				
							break;	
						case 'POPULATE-L3-PLAYER_TACKLE_IN_MATCH':
							processKabaddiProcedures('ANIMATE-IN-PLAYER_TACKLE_IN_MATCH');
							break;
						case 'POPULATE-L3-PLAYER_RAID_IN_MATCH':
							processKabaddiProcedures('ANIMATE-IN-PLAYER_RAID_IN_MATCH');
							break;
						case 'POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH':
							processKabaddiProcedures('ANIMATE-IN-PLAYER_ALL_ROUND_IN_MATCH');
							break;
						}
					}
					break;
				}
				break;	
        	}
    		processWaitingButtonSpinner('END_WAIT_TIMER');
			isMatchPolling = false;
	    },    
	    error : function(e) {    
	  	 	console.log('Error occured in ' + whatToProcess + ' with error description = ' + e);     
			isMatchPolling = false;
	    }    
	});
}
function addItemsToList(whatToProcess, dataToProcess)
{
	var div,row,header_text,sub_header_text,event_text,select,option,tr,th,thead,text,table,tbody,teamName;
	var cellCount=0;
	switch (whatToProcess) {
	case 'POPULATE-PLAYER':
		$('#selectPlayer').empty();
		if(match_data.homeTeamId ==  $('#selectTeam option:selected').val()){
			match_data.homeSquad.forEach(function(hs,index,arr){
				$('#selectPlayer').append(
					$(document.createElement('option')).prop({
	                value: hs.playerId,
	                text: hs.jersey_number + ' - ' + hs.full_name + '[' + hs.role + ']'
		        }))					
			});
			match_data.homeSubstitutes.forEach(function(hsub,index,arr){
				$('#selectPlayer').append(
					$(document.createElement('option')).prop({
					value: hsub.playerId,
					text: hsub.jersey_number + ' - ' + hsub.full_name + '[' + hsub.role + ']' + ' (SUB)'
				}))
			});
		}
		else {
			match_data.awaySquad.forEach(function(as,index,arr){
				$('#selectPlayer').append(
					$(document.createElement('option')).prop({
	                value: as.playerId,
	                text: as.jersey_number + ' - ' + as.full_name + '[' + as.role + ']'
		        }))					
			});
			match_data.awaySubstitutes.forEach(function(asub,index,arr){
				$('#selectPlayer').append(
					$(document.createElement('option')).prop({
					value: asub.playerId,
					text: asub.jersey_number + ' - ' + asub.full_name + '[' + asub.role + ']' + ' (SUB)'
				}))
			});
		}
		
		break;

	case 'PLAYER_TACKLE_IN_MATCH': case 'PLAYER_RAID_IN_MATCH': case 'PLAYER_ALL_ROUND_IN_MATCH': case 'THIS_SERIES_STATS_HOME': case "PLAYER_LAST_FIVE_RAIDS": 
	case 'SUBSTITUTE_OPTION': case 'SUPER_POINT-OPTIONS': case 'THIS_SERIES_HAVING_SUPER_RAIDS_AND_TACKLES': case 'SUBSTITUTE_BUG_OPTION':
		switch ($('#selectedBroadcaster').val()) {
			 case 'UPKL': case 'AKL': case 'KCL': case 'GIPKL':
			$('#select_graphic_options_div').empty();
	
			header_text = document.createElement('h6');
			header_text.innerHTML = getGraphicTitle(which_gfx) + ' - ' + document.getElementById('which_keypress').value;
			document.getElementById('select_graphic_options_div').appendChild(header_text);
			
			table = document.createElement('table');
			table.setAttribute('class', 'table table-bordered');
					
			tbody = document.createElement('tbody');
	
			table.appendChild(tbody);
			document.getElementById('select_graphic_options_div').appendChild(table);
			
			row = tbody.insertRow(tbody.rows.length);
			
			switch(whatToProcess){
				case 'SUBSTITUTE_OPTION': case 'SUBSTITUTE_BUG_OPTION':
					switch ($('#selectedBroadcaster').val()) {
					 case 'UPKL': case 'AKL': case 'KCL': case 'GIPKL':
					    
						select = document.createElement('select');
						select.style = 'width:200px';
						select.id = 'selectPlayer';
						select.name = select.id;
						
						if(document.getElementById('which_keypress').value == 1){
							dataToProcess.homeSquad.forEach(function(hs,index,arr){
								option = document.createElement('option');
								option.value = hs.playerId;
								option.text = hs.jersey_number + ' - ' + hs.full_name + ' - ' + dataToProcess.homeTeam.teamName4;
								select.appendChild(option);
							});
							dataToProcess.homeOtherSquad.forEach(function(hos,index,arr){
								option = document.createElement('option');
								option.value = hos.playerId;
								option.text = hos.jersey_number + ' - ' + hos.full_name + ' - ' + dataToProcess.homeTeam.teamName4 + ' (OTHER)';
								select.appendChild(option);
							});
						}else if(document.getElementById('which_keypress').value == 2){
							dataToProcess.awaySquad.forEach(function(as,index,arr){
								option = document.createElement('option');
								option.value = as.playerId;
								option.text = as.jersey_number + ' - ' + as.full_name + ' - ' + dataToProcess.awayTeam.teamName4;
								select.appendChild(option);
							});
							dataToProcess.awayOtherSquad.forEach(function(aos,index,arr){
								option = document.createElement('option');
								option.value = aos.playerId;
								option.text = aos.jersey_number + ' - ' + aos.full_name + ' - ' + dataToProcess.awayTeam.teamName4 + ' (OTHER)';
								select.appendChild(option);
							});
						}
						
						header_text = document.createElement('label');
						header_text.innerHTML = 'OUT PLAYER : '
						header_text.htmlFor = select.id;
						header_text.style.fontWeight = "bold";
						header_text.style.fontSize = "16px";
						
						row.insertCell(cellCount).appendChild(header_text).appendChild(select);
						cellCount = cellCount + 1;
						
						select = document.createElement('select');
						select.style = 'width:200px';
						select.id = 'selectSubPlayer';
						select.name = select.id;
						
						if(document.getElementById('which_keypress').value == 1){
							dataToProcess.homeSquad.forEach(function(hs,index,arr){
								option = document.createElement('option');
								option.value = hs.playerId;
								option.text = hs.jersey_number + ' - ' + hs.full_name + ' - ' + dataToProcess.homeTeam.teamName4;
								select.appendChild(option);
							});
							dataToProcess.homeOtherSquad.forEach(function(hos,index,arr){
								option = document.createElement('option');
								option.value = hos.playerId;
								option.text = hos.jersey_number + ' - ' + hos.full_name + ' - ' + dataToProcess.homeTeam.teamName4 + ' (OTHER)';
								select.appendChild(option);
							});
						}else if(document.getElementById('which_keypress').value == 2){
							dataToProcess.awaySquad.forEach(function(as,index,arr){
								option = document.createElement('option');
								option.value = as.playerId;
								option.text = as.jersey_number + ' - ' + as.full_name + ' - ' + dataToProcess.awayTeam.teamName4;
								select.appendChild(option);
							});
							dataToProcess.awayOtherSquad.forEach(function(aos,index,arr){
								option = document.createElement('option');
								option.value = aos.playerId;
								option.text = aos.jersey_number + ' - ' + aos.full_name + ' - ' + dataToProcess.awayTeam.teamName4 + ' (OTHER)';
								select.appendChild(option);
							});
						}
						
						header_text = document.createElement('label');
						header_text.innerHTML = 'IN PLAYER : '
						header_text.htmlFor = select.id;
						header_text.style.fontWeight = "bold";
						header_text.style.fontSize = "16px";
						
						row.insertCell(cellCount).appendChild(header_text).appendChild(select);
						cellCount = cellCount + 1;
						
						switch(whatToProcess){
						case 'SUBSTITUTE_BUG_OPTION':
							switch ($('#selectedBroadcaster').val()){
							case 'KCL':
								select = document.createElement('select');
								select.style = 'width:100px';
								select.id = 'selectPhoto';
								select.name = select.id;
								
								option = document.createElement('option');
								option.value = 'WITHOUT_PHOTO';
								option.text = 'WITHOUT PHOTO';
								select.appendChild(option);
								
								option = document.createElement('option');
								option.value = 'WITH_PHOTO';
								option.text = 'WITH PHOTO';
								select.appendChild(option);
										
								row.insertCell(cellCount).appendChild(select);
								cellCount = cellCount + 1;
								break;
							}
							break;
						}
						break;
					}
					break;
				case 'PLAYER_TACKLE_IN_MATCH': case 'PLAYER_RAID_IN_MATCH': case 'PLAYER_ALL_ROUND_IN_MATCH': case 'THIS_SERIES_STATS_HOME':
				case 'SUPER_POINT-OPTIONS': case 'THIS_SERIES_HAVING_SUPER_RAIDS_AND_TACKLES':
					switch ($('#selectedBroadcaster').val()) {
					 case 'UPKL': case 'AKL': case 'KCL': case 'GIPKL':
					    
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectPlayer';
						select.name = select.id;
						
						if(document.getElementById('which_keypress').value == 1){
							dataToProcess.homeSquad.forEach(function(hs,index,arr){
								option = document.createElement('option');
								option.value = hs.playerId;
								option.text = hs.jersey_number + ' - ' + hs.full_name + ' - ' + dataToProcess.homeTeam.teamName4;
								select.appendChild(option);
							});
							dataToProcess.homeOtherSquad.forEach(function(hos,index,arr){
								option = document.createElement('option');
								option.value = hos.playerId;
								option.text = hos.jersey_number + ' - ' + hos.full_name + ' - ' + dataToProcess.homeTeam.teamName4 + ' (OTHER)';
								select.appendChild(option);
							});
						}else if(document.getElementById('which_keypress').value == 2){
							dataToProcess.awaySquad.forEach(function(as,index,arr){
								option = document.createElement('option');
								option.value = as.playerId;
								option.text = as.jersey_number + ' - ' + as.full_name + ' - ' + dataToProcess.awayTeam.teamName4;
								select.appendChild(option);
							});
							dataToProcess.awayOtherSquad.forEach(function(aos,index,arr){
								option = document.createElement('option');
								option.value = aos.playerId;
								option.text = aos.jersey_number + ' - ' + aos.full_name + ' - ' + dataToProcess.awayTeam.teamName4 + ' (OTHER)';
								select.appendChild(option);
							});
						}
						
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectData';
						select.name = select.id;
						switch (whatToProcess){
							case 'PLAYER_TACKLE_IN_MATCH':
								option = document.createElement('option');
								option.value = 'STATS';
								option.text = 'TONIGHT';
								select.appendChild(option);
						
								option = document.createElement('option');
								option.value = 'DEFENDER_OF_THE_MATCH';
								option.text = 'DEFENDER OF THE MATCH';
								select.appendChild(option);
								
								row.insertCell(cellCount).appendChild(select);
								cellCount = cellCount + 1;
								break;
							case 'PLAYER_RAID_IN_MATCH':
								
								option = document.createElement('option');
								option.value = 'STATS';
								option.text = 'TONIGHT';
								select.appendChild(option);
						
								option = document.createElement('option');
								option.value = 'RAIDER_OF_THE_MATCH';
								option.text = 'RAIDER OF THE MATCH';
								select.appendChild(option);
								
								row.insertCell(cellCount).appendChild(select);
								cellCount = cellCount + 1;
								break;
							case 'PLAYER_ALL_ROUND_IN_MATCH':
								
								option = document.createElement('option');
								option.value = 'STATS';
								option.text = 'TONIGHT';
								select.appendChild(option);
						
								option = document.createElement('option');
								option.value = 'ALLROUNDER_OF_THE_MATCH';
								option.text = 'ALL-ROUNDER OF THE MATCH';
								select.appendChild(option);
								
								row.insertCell(cellCount).appendChild(select);
								cellCount = cellCount + 1;
								break;
							
							case 'THIS_SERIES_STATS_HOME': case 'THIS_SERIES_HAVING_SUPER_RAIDS_AND_TACKLES':
						
								option = document.createElement('option');
								option.value = 'RAIDER';
								option.text = 'RAIDER';
								select.appendChild(option);
								
								option = document.createElement('option');
								option.value = 'DEFENDER';
								option.text = 'DEFENDER';
								select.appendChild(option);
								
								row.insertCell(cellCount).appendChild(select);
								cellCount = cellCount + 1;
								
								select = document.createElement('select');
								select.style = 'width:150px';
								select.id = 'selecttyp';
								select.name = select.id;
								
								option = document.createElement('option');
								option.value = 'WITH_CUR';
								option.text = 'WITH CURRENT';
								select.appendChild(option);
								
								option = document.createElement('option');
								option.value = 'WITHOUT_CUR';
								option.text = 'WITHOUT CURRENT';
								select.appendChild(option);
								
								row.insertCell(cellCount).appendChild(select);
								cellCount = cellCount + 1;
								break;	
							case 'SUPER_POINT-OPTIONS':
								option = document.createElement('option');
								option.value = 'HIGHFIVE';
								option.text = 'HIGH 5';
								select.appendChild(option);
								
								option = document.createElement('option');
								option.value = 'SUPERTEN';
								option.text = 'SUPER 10';
								select.appendChild(option);
								
								row.insertCell(cellCount).appendChild(select);
								cellCount = cellCount + 1;
								break;
						}
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectPhoto';
						select.name = select.id;
						
						option = document.createElement('option');
						option.value = 'WITHOUT_PHOTO';
						option.text = 'WITHOUT PHOTO';
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = 'WITH_PHOTO';
						option.text = 'WITH PHOTO';
						select.appendChild(option);
								
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						break;
					}
					break;	
					case "PLAYER_LAST_FIVE_RAIDS":
					    select = document.createElement('select');
					    select.style = 'width:100px';
					    select.id = 'selectPlayer';
					    select.name = select.id;
					
					    //  A set to add unique player IDs
					    var addedPlayerIds = new Set();
					
					    if(document.getElementById('which_keypress').value == 1) {
					        dataToProcess.api_Match.playByRaids.forEach(function(ply) {
					            if(dataToProcess.homeTeam.teamApiId == ply.raiding_team_id) {
					                
					                dataToProcess.homeSquad.forEach(function(hs) {
					                    if(hs.playerAPIId == ply.raiding_player_id && !addedPlayerIds.has(ply.raiding_player_id)) {
					                        option = document.createElement('option');
					                        option.value =hs.playerAPIId;
					                        option.text = hs.jersey_number + ' - ' + hs.full_name;
					                        select.appendChild(option);    
					                        addedPlayerIds.add(ply.raiding_player_id);
					                    }
					                });
					                
					                dataToProcess.homeOtherSquad.forEach(function(hs) {
					                    if(hs.playerAPIId == ply.raiding_player_id && !addedPlayerIds.has(ply.raiding_player_id)) {
					                        option = document.createElement('option');
					                        option.value = hs.playerAPIId;
					                        option.text = hs.jersey_number + ' - ' + hs.full_name;
					                        select.appendChild(option);    
					                        addedPlayerIds.add(ply.raiding_player_id);
					                    }
					                });
					            }
					        });
					    } else if(document.getElementById('which_keypress').value == 2) {
					        dataToProcess.api_Match.playByRaids.forEach(function(ply) {
					            if(dataToProcess.awayTeam.teamApiId == ply.raiding_team_id) {
					                
					                dataToProcess.awaySquad.forEach(function(hs) {
					                    if(hs.playerAPIId == ply.raiding_player_id && !addedPlayerIds.has(ply.raiding_player_id)) {
					                        option = document.createElement('option');
					                        option.value = hs.playerAPIId;
					                        option.text = hs.jersey_number + ' - ' + hs.full_name;
					                        select.appendChild(option);    
					                        addedPlayerIds.add(ply.raiding_player_id);
					                    }
					                });
					                
					                dataToProcess.awayOtherSquad.forEach(function(hs) {
					                    if(hs.playerAPIId == ply.raiding_player_id && !addedPlayerIds.has(ply.raiding_player_id)) {
					                        option = document.createElement('option');
					                        option.value = hs.playerAPIId;
					                        option.text = hs.jersey_number + ' - ' + hs.full_name;
					                        select.appendChild(option);    
					                        addedPlayerIds.add(ply.raiding_player_id);
					                    }
					                });
					            }
					        });
					    }
					    row.insertCell(cellCount).appendChild(select);
					    cellCount = cellCount + 1;
					    
					    select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectPhoto';
						select.name = select.id;
						
						option = document.createElement('option');
						option.value = 'WITHOUT_PHOTO';
						option.text = 'WITHOUT PHOTO';
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = 'WITH_PHOTO';
						option.text = 'WITH PHOTO';
						select.appendChild(option);
								
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
					    break;	
			}
			
			switch (whatToProcess){
				case 'SUBSTITUTE_OPTION': case 'SUBSTITUTE_BUG_OPTION':
					option = document.createElement('input');
				    option.type = 'button';
					option.name = 'change_sub_btn';
					option.value = 'ChangeOn';
					option.id = option.name;
				    option.setAttribute('onclick',"processUserSelection(this)");
				    
				    row.insertCell(cellCount).appendChild(option);
					cellCount = cellCount + 1;
					break;
			}
			option = document.createElement('input');
		    option.type = 'button';
			switch (whatToProcess) {
				case 'SUBSTITUTE_OPTION':
					option.name = 'populate_sub_btn';
				    option.value = 'Populate Sub';
					break;
				case 'SUBSTITUTE_BUG_OPTION':
					option.name = 'populate_sub_bug_btn';
				    option.value = 'Populate Sub';
					break;
				case 'PLAYER_TACKLE_IN_MATCH':
				    option.name = 'populate_player_tackle_btn';
				    option.value = 'Populate Tackle';
					break;
				case 'PLAYER_RAID_IN_MATCH':
				    option.name = 'populate_player_raid_btn';
				    option.value = 'Populate Raid';
					break;	
				case 'PLAYER_ALL_ROUND_IN_MATCH':
					option.name = 'populate_player_allRound_btn';
				    option.value = 'Populate All Round';
					break;
				case 'THIS_SERIES_STATS_HOME':	
				 	option.name = 'populate_thisseries_stats_home_btn';
				    option.value = 'Populate This Series stats';
					break;	
				case 'PLAYER_LAST_FIVE_RAIDS':
					option.name = 'populate_player_lastFiveRaid_btn';
				    option.value = 'Populate';
					break;	
				case 'SUPER_POINT-OPTIONS':
					option.name = 'populate_super_point_btn';
				    option.value = 'Populate Super Points';
					break;
				case 'THIS_SERIES_HAVING_SUPER_RAIDS_AND_TACKLES':
					option.name = 'populate_series_having_raids_tackles_btn';
				    option.value = 'Populate Stats';
					break;

				
			}
			option.id = option.name;
		    option.setAttribute('onclick',"processUserSelection(this)");
		    option.addEventListener('click', function() {
   				this.blur();
			});
		    
		    div = document.createElement('div');
		    div.append(option);

			option = document.createElement('input');
			option.type = 'button';
			option.name = 'cancel_graphics_btn';
			option.id = option.name;
			option.value = 'Cancel';
			option.setAttribute('onclick','processUserSelection(this)');
	
		    div.append(option);
		    
		    row.insertCell(cellCount).appendChild(div);
		    cellCount = cellCount + 1;
		    
			document.getElementById('select_graphic_options_div').style.display = '';

			break;
		}
		break;
	case'EXCEL_LT_GRAPHICS-OPTIONS': case'EXCEL_FF_GRAPHICS-OPTIONS':
		$('#select_graphic_options_div').empty();
		header_text = document.createElement('h6');
		header_text.innerHTML = getGraphicTitle(which_gfx) + ' - ' + document.getElementById('which_keypress').value;;
		document.getElementById('select_graphic_options_div').appendChild(header_text);
		
		table = document.createElement('table');
		table.setAttribute('class', 'table table-bordered');
				
		tbody = document.createElement('tbody');

		table.appendChild(tbody);
		document.getElementById('select_graphic_options_div').appendChild(table);
		
		row = tbody.insertRow(tbody.rows.length);
		cellCount = 0; 
		switch(whatToProcess){
		case'EXCEL_LT_GRAPHICS-OPTIONS': case'EXCEL_FF_GRAPHICS-OPTIONS':
			select = document.createElement('select');
			select.style.width = '200px';
			select.id = 'selectGraphics';
			
			select.name = select.id;
			for (let i = 0; i < dataToProcess.length; i++) {
			     option = document.createElement('option');
			     option.value = dataToProcess[i];
			     option.text = dataToProcess[i];
			     select.appendChild(option);
			}
			row.insertCell(cellCount).appendChild(select);
	       	option.setAttribute('onclick',"processUserSelection(this)");
			cellCount++;
		 	
			option = document.createElement('input');
		    option.type = 'button';
		    switch(whatToProcess){
				case'EXCEL_FF_GRAPHICS-OPTIONS':
					option.name = 'populate_ff_graphics';
					break;
				case'EXCEL_LT_GRAPHICS-OPTIONS':
					option.name = 'populate_lt_graphics';
					break;
			}
			
			option.value = 'populate graphics';
		    option.id = option.name;
		    option.setAttribute('onclick',"processUserSelection(this)");
		    option.addEventListener('click', function() {
   				this.blur();
			});
		    option.style.marginLeft = '10px';
		    div = document.createElement('div');
		    div.append(option);
		
			option = document.createElement('input');
			option.type = 'button';
			
			option.name = 'cancel_graphics_btn';
			option.id = option.name;
			option.value = 'Cancel';
			option.setAttribute('onclick','processUserSelection(this)');
			option.style.marginLeft = '10px';
		    div.append(option);
		    
		    row.insertCell(1).appendChild(div);
		    
			document.getElementById('select_graphic_options_div').style.display = '';
			break;
		}
		break;
	case'FF-DOUBLE_MATCH_PROMO-OPTIONS':
	case 'FF_MATCH_PROMO-OPTIONS':	case 'LEADERBOARD_GFX-OPTIONS': case 'LT_LEADERBOARD_GFX-OPTIONS': case 'STAFF-OPTIONS': case 'TODAY_TOP_PERFORMER_GFX-OPTIONS':
	case 'HOME_TEAM_PLAYERPROFILE': case 'AWAY_TEAM_PLAYERPROFILE': case 'FF_TEAM_LINEUP-OPTION': case 'NAMESUPER-CARD-OPTIONS': case 'LT_TODAY_TOP_PERFORMER_GFX-OPTIONS':
	case 'NAMESUPER-OPTIONS': case 'NAMESUPER_HOME': case 'NAMESUPER_AWAY': case 'LT_MATCH_PROMO-OPTIONS': case 'FF_SQUAD-OPTION': case 'BUGS-OPTIONS':
	case 'HOME_TIME_OUT': case 'AWAY_TIME_OUT': case 'HOME_DEFENDER': case'TEAM_STANDINGS': case 'AWAY_DEFENDER': case 'FF_POINTS_TABLE-OPTIONS': case 'MINI_POINTS_TABLE-OPTIONS':
	case 'MINI-AS_STANDING-OPTIONS': case 'FF_TEAMS-OPTIONS': case 'FF_ORDER_OF_PLAY-OPTIONS': case 'FF_FULL_PLAYER_SQUAD-OPTIONS': case 'FF_TACTICAL_LINEUP-OPTION':
	case 'FF_TEAM_SQUAD-OPTION': case 'FF_TEAM_SUB-OPTION':
		switch ($('#selectedBroadcaster').val()) {
			 case 'UPKL': case 'AKL': case 'KCL': case 'GIPKL':
			$('#select_graphic_options_div').empty();
	
			header_text = document.createElement('h6');
			header_text.innerHTML = getGraphicTitle(which_gfx) + ' - ' + document.getElementById('which_keypress').value;;
			document.getElementById('select_graphic_options_div').appendChild(header_text);
			
			table = document.createElement('table');
			table.setAttribute('class', 'table table-bordered');
					
			tbody = document.createElement('tbody');
	
			table.appendChild(tbody);
			document.getElementById('select_graphic_options_div').appendChild(table);
			
			row = tbody.insertRow(tbody.rows.length);
			switch(whatToProcess){
				case 'FF_TEAMS-OPTIONS':
					select = document.createElement('select');
					select.style = 'width:130px';
					select.id = 'selectCatogary';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'men';
					option.text = 'Men';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'women';
					option.text = 'Women';
					select.appendChild(option);
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					break;
				case 'FF_ORDER_OF_PLAY-OPTIONS':
					select = document.createElement('select');
					select.style = 'width:130px';
					select.id = 'selectDays';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'today';
					option.text = 'Today';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'tomorrow';
					option.text = 'Tomorrow';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'day_after_tomorrow';
					option.text = 'Day After Tomorrow';
					select.appendChild(option);
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					
					select = document.createElement('select');
					select.style = 'width:130px';
					select.id = 'selectPoints';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'highlight';
					option.text = 'HighLight';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'dehighlight';
					option.text = 'DeHighLight';
					select.appendChild(option);
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					
					select = document.createElement('select');
					select.style = 'width:130px';
					select.id = 'selectHeader';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'order_of_play';
					option.text = 'Order Of Play';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'results';
					option.text = 'Results';
					select.appendChild(option);
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					break;
				case 'FF_POINTS_TABLE-OPTIONS':
					select = document.createElement('select');
					select.style = 'width:130px';
					select.id = 'selectPoints';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'Highlight';
					option.text = 'Highlight';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'DeHighlight';
					option.text = 'Dehighlight';
					select.appendChild(option);
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					
					break;	
				case 'MINI_POINTS_TABLE-OPTIONS': case 'MINI-AS_STANDING-OPTIONS':
					
					switch ($('#selectedBroadcaster').val()){
						case 'GIPKL':
							select = document.createElement('select');
							select.style = 'width:130px';
							select.id = 'selectPoints';
							select.name = select.id;
							
							option = document.createElement('option');
							option.value = '1';
							option.text = '1 To 6';
							select.appendChild(option);
							
							option = document.createElement('option');
							option.value = '7';
							option.text = '7 To 12';
							select.appendChild(option);
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
					
							select = document.createElement('select');
							select.style = 'width:130px';
							select.id = 'selectCatogary';
							select.name = select.id;
							
							option = document.createElement('option');
							option.value = 'men';
							option.text = 'Men';
							select.appendChild(option);
							
							option = document.createElement('option');
							option.value = 'women';
							option.text = 'Women';
							select.appendChild(option);
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							break;
						case 'KCL':
							select = document.createElement('select');
							select.style = 'width:130px';
							select.id = 'selectPoints';
							select.name = select.id;
							
							option = document.createElement('option');
							option.value = 'Highlight';
							option.text = 'HIghlight';
							select.appendChild(option);
							
							option = document.createElement('option');
							option.value = 'Dehighlight';
							option.text = 'Dehighlight';
							select.appendChild(option);
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							break;	
					}
					break;
				case 'STAFF-OPTIONS':
					select = document.createElement('select');
					select.style = 'width:130px';
					select.id = 'selectStaff';
					select.name = select.id;
					
					dataToProcess.forEach(function(st,index,arr1){
						if(st.clubId == home_team){
							option = document.createElement('option');
							option.value = st.staffId;
							option.text = st.name + " - " + home_team_name ;
							select.appendChild(option);
						}else if(st.clubId == away_team){
							option = document.createElement('option');
							option.value = st.staffId;
							option.text = st.name + " - " + away_team_name ;
							select.appendChild(option);
						}
					});
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					
					select = document.createElement('select');
					select.style = 'width:100px';
					select.id = 'selectCaptainWicketKeeper';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'NONE';
					option.text = '';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'yellow';
					option.text = 'YELLOW CARD';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'red';
					option.text = 'RED CARD';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'green';
					option.text = 'GREEN CARD';
					select.appendChild(option);
					
					select.setAttribute('onchange',"processUserSelection(this)");
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					
					break;
				case 'LT_LEADERBOARD_GFX-OPTIONS':
					
					select = document.createElement('select');
					select.style = 'width:100px';
					select.id = 'selectType';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'RAIDER';
					option.text = 'TOP RAIDERS';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'DEFENDER';
					option.text = 'TOP DEFENDERS';
					select.appendChild(option);
					
					/*option = document.createElement('option');
					option.value = 'ALL_ROUNDER';
					option.text = 'TOP ALL ROUNDER';
					select.appendChild(option);*/
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					
					select = document.createElement('select');
					select.style = 'width:150px';
					select.id = 'selecttyp';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'WITH_CUR';
					option.text = 'WITH CURRENT';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'WITHOUT_CUR';
					option.text = 'WITHOUT CURRENT';
					select.appendChild(option);
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					break;
				case 'LT_TODAY_TOP_PERFORMER_GFX-OPTIONS':
					
					select = document.createElement('select');
					select.style = 'width:100px';
					select.id = 'selectType';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'RAIDER';
					option.text = 'TOP RAIDERS';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'DEFENDER';
					option.text = 'TOP DEFENDERS';
					select.appendChild(option);
					
					/*option = document.createElement('option');
					option.value = 'ALL_ROUNDER';
					option.text = 'TOP ALL ROUNDER';
					select.appendChild(option);*/
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					break;	
				case 'TODAY_TOP_PERFORMER_GFX-OPTIONS':
					select = document.createElement('select');
					select.style = 'width:100px';
					select.id = 'selectGfx';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'TOP_3';
					option.text = 'TOP 3';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'TOP_5';
					option.text = 'TOP 5';
					select.appendChild(option);
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					
					select = document.createElement('select');
					select.style = 'width:100px';
					select.id = 'selectType';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'RAIDER';
					option.text = 'TOP RAIDERS';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'DEFENDER';
					option.text = 'TOP DEFENDERS';
					select.appendChild(option);
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					break;		
				case 'LEADERBOARD_GFX-OPTIONS':
					select = document.createElement('select');
					select.style = 'width:100px';
					select.id = 'selectGfx';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'TOP_3';
					option.text = 'TOP 3';
					select.appendChild(option);
					
					/*option = document.createElement('option');
					option.value = 'TOP_5';
					option.text = 'TOP 5';
					select.appendChild(option);*/
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					
					select = document.createElement('select');
					select.style = 'width:150px';
					select.id = 'selectType';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'RAIDER';
					option.text = 'TOP RAIDERS';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'DEFENDER';
					option.text = 'TOP DEFENDERS';
					select.appendChild(option);
					
					/*option = document.createElement('option');
					option.value = 'ALL_ROUNDER';
					option.text = 'TOP ALL ROUNDER';
					select.appendChild(option);*/
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					
					select = document.createElement('select');
					select.style = 'width:150px';
					select.id = 'selecttyp';
					select.name = select.id;
					
					option = document.createElement('option');
					option.value = 'WITH_CUR';
					option.text = 'WITH CURRENT';
					select.appendChild(option);
					
					option = document.createElement('option');
					option.value = 'WITHOUT_CUR';
					option.text = 'WITHOUT CURRENT';
					select.appendChild(option);
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					break;	
				case 'FF_FULL_PLAYER_SQUAD-OPTIONS':
					select = document.createElement('select');
					select.style = 'width:130px';
					select.id = 'selectTeam';
					select.name = select.id;
					dataToProcess.forEach(function(team,index,arr1){	
						option = document.createElement('option');
	                    option.value = team.teamId;
	                    option.text = team.teamName1 + ' (' + team.category + ')';
	                    select.appendChild(option);
	                });
					
					row.insertCell(cellCount).appendChild(select);
					cellCount = cellCount + 1;
					break;
				case'FF-DOUBLE_MATCH_PROMO-OPTIONS':
				switch ($('#selectedBroadcaster').val()){
					case 'AKL': 
						select = document.createElement('select');
						select.id = 'selectDoubleID';
						select.name = select.id;

						option = document.createElement('option');
						option.value = 'today';
						option.text = 'Today';
						select.appendChild(option);

						option = document.createElement('option');
						option.value = 'tomorrow';
						option.text = 'Tomorrow';
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = 'day_after_tomorrow';
						option.text = 'Day After Tomorrow';
						select.appendChild(option);

						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
					break;
					}
				break;
				case 'FF_MATCH_PROMO-OPTIONS': case 'LT_MATCH_PROMO-OPTIONS':
					switch ($('#selectedBroadcaster').val()) {
					 case 'UPKL': case 'AKL': case 'KCL': case 'GIPKL':
						select = document.createElement('select');
						select.style = 'width:130px';
						select.id = 'selectMatchPromo';
						select.name = select.id;
						dataToProcess.forEach(function(oop,index,arr1){	
							option = document.createElement('option');
		                    option.value = oop.matchnumber;
		                    option.text = oop.matchnumber + ' - ' + oop.home_Team.teamName1 + ' Vs ' + oop.away_Team.teamName1 ;
		                    select.appendChild(option);
		                });
						
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectType';
						select.name = select.id;
						
						option = document.createElement('option');
						option.value = 'WITHOUT_TIME';
						option.text = 'WITHOUT TIME';
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = 'WITH_TIME';
						option.text = 'WITH TIME';
						select.appendChild(option);
						
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						break;
					}
					break;
				case 'BUGS-OPTIONS':
					switch ($('#selectedBroadcaster').val()) {
					 case 'UPKL': case 'AKL': case 'KCL': case 'GIPKL':
						select = document.createElement('select');
						select.style = 'width:130px';
						select.id = 'selectBugs';
						select.name = select.id;
						dataToProcess.forEach(function(bug,index,arr1){
							option = document.createElement('option');
							option.value = bug.bugId;
							option.text = bug.prompt ;
							select.appendChild(option);
						});
						
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						break;
					}
					break;
				case'NAMESUPER-OPTIONS': case 'NAMESUPER_SINGLELINE-OPTIONS':
					switch ($('#selectedBroadcaster').val()) {
					 case 'UPKL': case 'AKL': case 'KCL': case 'GIPKL':
					    
						select = document.createElement('select');
						select.style = 'width:130px';
						select.id = 'selectNameSuper';
						select.name = select.id;
						dataToProcess.forEach(function(ns,index,arr1){
							option = document.createElement('option');
							option.value = ns.namesuperId;
							option.text = ns.subHeader ;
							select.appendChild(option);
						});
						
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						break;
					}
					break;
				case 'FF_TACTICAL_LINEUP-OPTION':
					switch ($('#selectedBroadcaster').val()){
					case 'GIPKL':
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectTeam';
						select.name = select.id;
						
						option = document.createElement('option');
						option.value = match_data.homeTeamId;
						option.text = match_data.homeTeam.teamName4;
						select.appendChild(option);
									
						option = document.createElement('option');
						option.value = match_data.awayTeamId;
						option.text = match_data.awayTeam.teamName4;
						select.appendChild(option);
						
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						break;	
					}
					break;
				case 'FF_TEAM_SQUAD-OPTION':
					switch ($('#selectedBroadcaster').val()){
						case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
							select = document.createElement('select');
							select.style = 'width:100px';
							select.id = 'selectTeam';
							select.name = select.id;
							
							dataToProcess.forEach(function(tm,index,arr1){
								option = document.createElement('option');
								option.value = tm.teamId;
								option.text = tm.teamName1;
								select.appendChild(option);
							});
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							break;
					}
					break;	
				case 'FF_TEAM_LINEUP-OPTION': case 'FF_SQUAD-OPTION': case 'FF_TEAM_SUB-OPTION':
					switch ($('#selectedBroadcaster').val()){
						case 'UPKL': case 'AKL': case 'GIPKL': case 'KCL':
							select = document.createElement('select');
							select.style = 'width:100px';
							select.id = 'selectTeam';
							select.name = select.id;
							
							option = document.createElement('option');
							option.value = match_data.homeTeamId;
							option.text = match_data.homeTeam.teamName4;
							select.appendChild(option);
										
							option = document.createElement('option');
							option.value = match_data.awayTeamId;
							option.text = match_data.awayTeam.teamName4;
							select.appendChild(option);
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							break;
					}
					break;
				case'TEAM_STANDINGS':
					var selectTeam = document.createElement('select');
					selectTeam.style = 'width:150px';
					selectTeam.id = 'selectTeam';
					selectTeam.name = 'selectTeam';
	
					option = document.createElement('option');
					option.value = dataToProcess.homeTeam.teamId;
					option.text = dataToProcess.homeTeam.teamName4;
					selectTeam.appendChild(option);
	
					option = document.createElement('option');
					option.value = dataToProcess.awayTeam.teamId;
					option.text = dataToProcess.awayTeam.teamName4;
					selectTeam.appendChild(option);
	
					row.insertCell(cellCount).appendChild(selectTeam);
					cellCount++;
					break;
				case 'HOME_DEFENDER': case 'AWAY_DEFENDER':
					switch ($('#selectedBroadcaster').val()){
						case 'UPKL': case 'AKL': case 'GIPKL':  case 'KCL':
							select = document.createElement('select');
							select.style = 'width:100px';
							select.id = 'selectPlayer';
							select.name = select.id;
							
							switch(whatToProcess){
								case 'HOME_DEFENDER':
									dataToProcess.homeSquad.forEach(function(hs,index,arr){
										option = document.createElement('option');
										option.value = hs.playerAPIId + ',' + dataToProcess.homeTeam.teamId;
										option.text = hs.jersey_number + ' - ' + hs.full_name + ' - ' + dataToProcess.homeTeam.teamName4;
										select.appendChild(option);
									});
									dataToProcess.homeSubstitutes.forEach(function(hos,index,arr){
										option = document.createElement('option');
										option.value = hos.playerAPIId + ',' + dataToProcess.homeTeam.teamId;
										option.text = hos.jersey_number + ' - ' + hos.full_name + ' - ' + dataToProcess.homeTeam.teamName4;
										select.appendChild(option);
									});
									break;
								case 'AWAY_DEFENDER':
									dataToProcess.awaySquad.forEach(function(as,index,arr){
										option = document.createElement('option');
										option.value = as.playerAPIId + ',' + dataToProcess.awayTeam.teamId;
										option.text = as.jersey_number + ' - ' + as.full_name + ' - ' + dataToProcess.awayTeam.teamName4;
										select.appendChild(option);
									});
									dataToProcess.awaySubstitutes.forEach(function(aos,index,arr){
										option = document.createElement('option');
										option.value = aos.playerAPIId + ',' + dataToProcess.awayTeam.teamId;
										option.text = aos.jersey_number + ' - ' + aos.full_name + ' - ' + dataToProcess.awayTeam.teamName4;
										select.appendChild(option);
									});
									break;
							}
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							break;
					}
					break;
				case 'HOME_TIME_OUT': case 'AWAY_TIME_OUT':
					switch ($('#selectedBroadcaster').val()){
						case 'UPKL': case 'AKL': case 'GIPKL':  case 'KCL':
							select = document.createElement('select');
							select.style = 'width:100px';
							select.id = 'selectPlayer';
							select.name = select.id;
							
							switch(whatToProcess){
								case 'HOME_TIME_OUT':
									dataToProcess.homeSquad.forEach(function(hs,index,arr){
										option = document.createElement('option');
										option.value = hs.playerAPIId;
										for(var k = 0; k <= dataToProcess.api_Match.homeTeamStats.playerStats.length - 1; k++){
											if(dataToProcess.api_Match.homeTeamStats.playerStats[k].playerId == hs.playerAPIId){
												option.text = hs.jersey_number + ' - ' + hs.full_name + ' - ' + dataToProcess.homeTeam.teamName4 + ' - ' +
													secondsTimeSpanToHMS(dataToProcess.api_Match.homeTeamStats.playerStats[k].time_off_court);
											}
										}
										select.appendChild(option);
									});
									dataToProcess.homeSubstitutes.forEach(function(hos,index,arr){
										option = document.createElement('option');
										option.value = hos.playerAPIId;
										for(var k = 0; k <= dataToProcess.api_Match.homeTeamStats.playerStats.length - 1; k++){
											if(dataToProcess.api_Match.homeTeamStats.playerStats[k].playerId == hos.playerAPIId){
												option.text = hos.jersey_number + ' - ' + hos.full_name + ' - ' + dataToProcess.homeTeam.teamName4 + ' - ' +
													secondsTimeSpanToHMS(dataToProcess.api_Match.homeTeamStats.playerStats[k].time_off_court);
											}
										}
										select.appendChild(option);
									});
									break;
								case 'AWAY_TIME_OUT':
									dataToProcess.awaySquad.forEach(function(as,index,arr){
										option = document.createElement('option');
										option.value = as.playerAPIId;
										for(var k = 0; k <= dataToProcess.api_Match.awayTeamStats.playerStats.length - 1; k++){
											if(dataToProcess.api_Match.awayTeamStats.playerStats[k].playerId == as.playerAPIId){
												option.text = as.jersey_number + ' - ' + as.full_name + ' - ' + dataToProcess.awayTeam.teamName4 + ' - ' +
													secondsTimeSpanToHMS(dataToProcess.api_Match.awayTeamStats.playerStats[k].time_off_court);
											}
										}
										select.appendChild(option);
									});
									dataToProcess.awaySubstitutes.forEach(function(aos,index,arr){
										option = document.createElement('option');
										option.value = aos.playerAPIId;
										for(var k = 0; k <= dataToProcess.api_Match.awayTeamStats.playerStats.length - 1; k++){
											if(dataToProcess.api_Match.awayTeamStats.playerStats[k].playerId == aos.playerAPIId){
												option.text = aos.jersey_number + ' - ' + aos.full_name + ' - ' + dataToProcess.awayTeam.teamName4 + ' - ' +
													secondsTimeSpanToHMS(dataToProcess.api_Match.awayTeamStats.playerStats[k].time_off_court);
											}
										}
										select.appendChild(option);
									});
									break;
							}
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							
							select = document.createElement('select');
							select.style = 'width:100px';
							select.id = 'selectPhoto';
							select.name = select.id;
							
							option = document.createElement('option');
							option.value = 'WITHOUT_PHOTO';
							option.text = 'WITHOUT PHOTO';
							select.appendChild(option);
							
							option = document.createElement('option');
							option.value = 'WITH_PHOTO';
							option.text = 'WITH PHOTO';
							select.appendChild(option);
									
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							break;
					}
					break;
				case 'HOME_TEAM_PLAYERPROFILE': case 'AWAY_TEAM_PLAYERPROFILE':

					switch ($('#selectedBroadcaster').val()){
						case 'UPKL': case 'AKL': case 'GIPKL':  case 'KCL':
							select = document.createElement('select');
							select.style = 'width:100px';
							select.id = 'selectProfile';
							select.name = select.id;
							switch(whatToProcess){
								case 'HOME_TEAM_PLAYERPROFILE':
									dataToProcess.homeSquad.forEach(function(hs,index,arr){
										option = document.createElement('option');
										option.value = hs.playerId;
										option.text = hs.jersey_number + ' - ' + hs.full_name + ' - ' + dataToProcess.homeTeam.teamName4;
										select.appendChild(option);
									});
									dataToProcess.homeOtherSquad.forEach(function(hos,index,arr){
										option = document.createElement('option');
										option.value = hos.playerId;
										option.text = hos.jersey_number + ' - ' + hos.full_name + ' - ' + dataToProcess.homeTeam.teamName4 + ' (OTHER)';
										select.appendChild(option);
									});
									break;
								case 'AWAY_TEAM_PLAYERPROFILE':
									dataToProcess.awaySquad.forEach(function(as,index,arr){
										option = document.createElement('option');
										option.value = as.playerId;
										option.text = as.jersey_number + ' - ' + as.full_name + ' - ' + dataToProcess.awayTeam.teamName4;
										select.appendChild(option);
									});
									dataToProcess.awayOtherSquad.forEach(function(aos,index,arr){
										option = document.createElement('option');
										option.value = aos.playerId;
										option.text = aos.jersey_number + ' - ' + aos.full_name + ' - ' + dataToProcess.awayTeam.teamName4 + ' (OTHER)';
										select.appendChild(option);
									});
									break;
							}
						
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							
							select = document.createElement('select');
							select.style = 'width:100px';
							select.id = 'selectMatch';
							select.name = select.id;
							
							option = document.createElement('option');
							option.value = 'MATCH';
							option.text = 'In Match';
							select.appendChild(option);
							
							option = document.createElement('option');
							option.value = 'TOURNAMENT';
							option.text = 'Tournament';
							select.appendChild(option);
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							
							select = document.createElement('select');
							select.style = 'width:100px';
							select.id = 'selectRole';
							select.name = select.id;
							
							option = document.createElement('option');
							option.value = 'RAIDER';
							option.text = 'Raider';
							select.appendChild(option);
							
							option = document.createElement('option');
							option.value = 'DEFENDER';
							option.text = 'Defender';
							select.appendChild(option);
							
							option = document.createElement('option');
							option.value = 'ALL-ROUNDER';
							option.text = 'All-Rounder';
							select.appendChild(option);
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							
							select = document.createElement('select');
							select.style = 'width:150px';
							select.id = 'selecttyp';
							select.name = select.id;
							
							option = document.createElement('option');
							option.value = 'WITH_CUR';
							option.text = 'WITH CURRENT';
							select.appendChild(option);
							
							option = document.createElement('option');
							option.value = 'WITHOUT_CUR';
							option.text = 'WITHOUT CURRENT';
							select.appendChild(option);
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							
							select = document.createElement('select');
							select.style = 'width:150px';
							select.id = 'selectphoto';
							select.name = select.id;
							
							option = document.createElement('option');
							option.value = 'WITH_PHOTO';
							option.text = 'WITH PHOTO';
							select.appendChild(option);
							
							option = document.createElement('option');
							option.value = 'WITH_VIDEO';
							option.text = 'WITH VIDEO';
							select.appendChild(option);
							
							row.insertCell(cellCount).appendChild(select);
							cellCount = cellCount + 1;
							break;
					}
					break;
				case'NAMESUPER_HOME': 
					switch ($('#selectedBroadcaster').val()) {
					case 'UPKL': case 'AKL': case 'GIPKL':  case 'KCL':
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectPlayer';
						select.name = select.id;
						
						dataToProcess.homeSquad.forEach(function(hs,index,arr){
							option = document.createElement('option');
							option.value = hs.playerId;
							option.text = hs.jersey_number + ' - ' + hs.full_name + ' - ' + dataToProcess.homeTeam.teamName4;
							select.appendChild(option);
						});
						dataToProcess.homeOtherSquad.forEach(function(hos,index,arr){
							option = document.createElement('option');
							option.value = hos.playerId;
							option.text = hos.jersey_number + ' - ' + hos.full_name + ' - ' + dataToProcess.homeTeam.teamName4 + ' (OTHER)';
							select.appendChild(option);
						});
						
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectData';
						select.name = select.id;
						
						switch(whatToProcess){
							case'NAMESUPER_HOME':
								option = document.createElement('option');
								option.value = 'CAPTAIN';
								option.text = 'CAPTAIN';
								select.appendChild(option);
								
								option = document.createElement('option');
								option.value = 'PLAYER OF THE MATCH';
								option.text = 'PLAYER OF THE MATCH';
								select.appendChild(option);
								
								option = document.createElement('option');
								option.value = 'GAME CHANGER';
								option.text = 'GAME CHANGER';
								select.appendChild(option);
								
								option = document.createElement('option');
								option.value = 'PLAYER';
								option.text = 'PLAYER';
								select.appendChild(option);
							break;
						}
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectPhoto';
						select.name = select.id;
						
						switch(whatToProcess){
							case'NAMESUPER_HOME':
								option = document.createElement('option');
								option.value = 'WITHOUT_PHOTO';
								option.text = 'WITHOUT PHOTO';
								select.appendChild(option);
								
								option = document.createElement('option');
								option.value = 'WITH_PHOTO';
								option.text = 'WITH PHOTO';
								select.appendChild(option);
							break;
						}
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						break;
					}
					break;
					
				case'NAMESUPER_AWAY':
					switch ($('#selectedBroadcaster').val()) {
					case 'UPKL': case 'AKL': case 'GIPKL':  case 'KCL':
					    
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectPlayer';
						select.name = select.id;
						
						dataToProcess.awaySquad.forEach(function(as,index,arr){
							option = document.createElement('option');
							option.value = as.playerId;
							option.text = as.jersey_number + ' - ' + as.full_name + ' - ' + dataToProcess.awayTeam.teamName4;
							select.appendChild(option);
						});
						dataToProcess.awayOtherSquad.forEach(function(aos,index,arr){
							option = document.createElement('option');
							option.value = aos.playerId;
							option.text = aos.jersey_number + ' - ' + aos.full_name + ' - ' + dataToProcess.awayTeam.teamName4 + ' (OTHER)';
							select.appendChild(option);
						});
						
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectData';
						select.name = select.id;
						
						option = document.createElement('option');
						option.value = 'CAPTAIN';
						option.text = 'CAPTAIN';
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = 'PLAYER OF THE MATCH';
						option.text = 'PLAYER OF THE MATCH';
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = 'GAME CHANGER';
						option.text = 'GAME CHANGER';
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = 'PLAYER';
						option.text = 'PLAYER';
						select.appendChild(option);
						
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectPhoto';
						select.name = select.id;
						
						switch(whatToProcess){
							case'NAMESUPER_AWAY':
								option = document.createElement('option');
								option.value = 'WITHOUT_PHOTO';
								option.text = 'WITHOUT PHOTO';
								select.appendChild(option);
								
								option = document.createElement('option');
								option.value = 'WITH_PHOTO';
								option.text = 'WITH PHOTO';
								select.appendChild(option);
							break;
						}
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						break;
					}
					break;
				case 'NAMESUPER-CARD-OPTIONS':
					switch ($('#selectedBroadcaster').val()) {
					case 'UPKL': case 'AKL': case 'GIPKL':  case 'KCL':
					    
						select = document.createElement('select');
						select.id = 'selectTeam';
						select.name = select.id;
						
						option = document.createElement('option');
						option.value = dataToProcess.homeTeamId;
						option.text = dataToProcess.homeTeam.teamName1;
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = dataToProcess.awayTeamId;
						option.text = dataToProcess.awayTeam.teamName1;
						select.appendChild(option);
					
						select.setAttribute('onchange',"processUserSelection(this)");
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectCaptainWicketKeeper';
						select.name = select.id;
						
						option = document.createElement('option');
						option.value = 'yellow';
						option.text = 'YELLOW CARD';
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = 'red';
						option.text = 'RED CARD';
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = 'green';
						option.text = 'GREEN CARD';
						select.appendChild(option);
						
						select.setAttribute('onchange',"processUserSelection(this)");
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectPlayer';
						select.name = select.id;
						
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						
						select = document.createElement('select');
						select.style = 'width:100px';
						select.id = 'selectPhoto';
						select.name = select.id;
						
						option = document.createElement('option');
						option.value = 'WITHOUT_PHOTO';
						option.text = 'WITHOUT PHOTO';
						select.appendChild(option);
						
						option = document.createElement('option');
						option.value = 'WITH_PHOTO';
						option.text = 'WITH PHOTO';
						select.appendChild(option);
								
						row.insertCell(cellCount).appendChild(select);
						cellCount = cellCount + 1;
						break;
					}
					break;		
			}
			
			option = document.createElement('input');
		    option.type = 'button';
			switch (whatToProcess) {
				case 'FF_ORDER_OF_PLAY-OPTIONS':
					option.name = 'populate_ff_order_of_play_btn';
			    	option.value = 'Populate FF Order Of Play';
			    	break;
				case 'FF_POINTS_TABLE-OPTIONS':
					option.name = 'populate_ff_points_table_btn';
			    	option.value = 'Populate FF Points Table';
			    	break;
				case 'MINI_POINTS_TABLE-OPTIONS':
					option.name = 'populate_mini_points_table_btn';
			    	option.value = 'Populate Mini Points Table';
			    	break;
				case 'MINI-AS_STANDING-OPTIONS':
					option.name = 'populate_mini_as_standing_btn';
			    	option.value = 'Populate Mini As Standing';
			    	break;
				case 'FF_TEAMS-OPTIONS':
					option.name = 'populate_ff_teams_btn';
			    	option.value = 'Populate FF Teams';
			    	break;
				case 'STAFF-OPTIONS':
					option.name = 'populate_staff_btn';
			    	option.value = 'Populate Staff';
			    	break;
				case 'FF_FULL_PLAYER_SQUAD-OPTIONS':
					option.name = 'populate_ff_full_player_squad_btn';
				    option.value = 'Populate FF Full Player Squad';
					break;
				case 'FF_MATCH_PROMO-OPTIONS':
					option.name = 'populate_ff_match_promo_btn';
				    option.value = 'Populate MatchPromo';
					break;
				case 'FF-DOUBLE_MATCH_PROMO-OPTIONS':
					option.name = 'populate_ff_double_match_promo_btn';
					option.value = 'Populate Double MatchPromo';
					break;
				case 'LT_MATCH_PROMO-OPTIONS':
					option.name = 'populate_lt_match_promo_btn';
				    option.value = 'Populate MatchPromo';
					break;	
				case 'HOME_TEAM_PLAYERPROFILE':
					option.name = 'populate_ff_home_pp_btn';
				    option.value = 'Populate Home PP';
					break;
				case 'AWAY_TEAM_PLAYERPROFILE':
					option.name = 'populate_ff_away_pp_btn';
				    option.value = 'Populate Away PP';
					break;
				case 'FF_TACTICAL_LINEUP-OPTION':
					option.name = 'populate_ff_tactical_btn';
				    option.value = 'Populate Tactical';
					break;
				case 'FF_TEAM_SUB-OPTION':
					option.name = 'populate_ff_team_sub_btn';
				    option.value = 'Populate TeamLine-Up';
					break;
				case 'FF_TEAM_LINEUP-OPTION':
					option.name = 'populate_ff_team_lineup_btn';
				    option.value = 'Populate TeamLine-Up';
					break;
				case 'FF_TEAM_SQUAD-OPTION':
					option.name = 'populate_ff_team_squad_btn';
				    option.value = 'Populate TeamLine-Up';
					break;
				case 'FF_SQUAD-OPTION':
					option.name = 'populate_squad_btn';
				    option.value = 'Populate Squad';
					break;
				case 'BUGS-OPTIONS':
					option.name = 'populate_bugs_btn';
				    option.value = 'Populate Bugs';
					break;
				case'NAMESUPER-OPTIONS':
				    option.name = 'populate_namesuper_btn';
				    option.value = 'Populate Namesuper';
					break;
				case 'TEAM_STANDINGS':
					option.name = 'populate_team_standings_btn';
				    option.value = 'Populate Team standings';
					break;
				case 'HOME_DEFENDER':
					option.name = 'populate_home_defender_btn';
				    option.value = 'Populate Home Defender';
					break;
				case 'AWAY_DEFENDER':
					option.name = 'populate_away_defender_btn';
				    option.value = 'Populate Away Defender';
					break;
				case 'HOME_TIME_OUT':
					option.name = 'populate_home_time_out_btn';
				    option.value = 'Populate Home Time Out';
					break;
				case 'AWAY_TIME_OUT':
					option.name = 'populate_away_time_out_btn';
				    option.value = 'Populate Away Time Out';
					break;
				case'NAMESUPER_HOME':
				    option.name = 'populate_namesuper_home_btn';
				    option.value = 'Populate Namesuper';
					break;
				case'NAMESUPER_AWAY':
				    option.name = 'populate_namesuper_away_btn';
				    option.value = 'Populate Namesuper';
					break;
				case 'NAMESUPER-CARD-OPTIONS':
					option.name = 'populate_namesuper_card_btn';
			    	option.value = 'Populate Namesuper Card';
			    	break;
				case 'LEADERBOARD_GFX-OPTIONS': 
					option.name = 'populate_leaderboard_btn';
				    option.value = 'Populate Leaderboard';
					break;
				case 'LT_LEADERBOARD_GFX-OPTIONS':
					option.name = 'populate_lt_leaderboard_btn';
				    option.value = 'Populate Leaderboard';
					break;
				case 'TODAY_TOP_PERFORMER_GFX-OPTIONS':
					option.name = 'populate_top_performer_btn';
				    option.value = 'Populate Leaderboard';
					break;
				case 'LT_TODAY_TOP_PERFORMER_GFX-OPTIONS':
					option.name = 'populate_lt_top_performer_btn';
				    option.value = 'Populate Leaderboard';
					break;
				
			}
			option.id = option.name;
		    option.setAttribute('onclick',"processUserSelection(this)");
		    option.addEventListener('click', function() {
   				this.blur();
			});
		    
		    div = document.createElement('div');
		    div.append(option);
			row.insertCell(cellCount).appendChild(div);
			cellCount = cellCount + 1;

			option = document.createElement('input');
			option.type = 'button';
			option.name = 'cancel_graphics_btn';
			option.id = option.name;
			option.value = 'Cancel';
			option.setAttribute('onclick','processUserSelection(this)');
			option.addEventListener('click', function() {
   				this.blur();
			});
	
		    div.append(option);
		    
		    row.insertCell(cellCount).appendChild(div);
		    cellCount = cellCount + 1;
		    
			document.getElementById('select_graphic_options_div').style.display = '';

			break;
		}
		break;		
	case 'IDENT-OPTIONS': case 'IDENT_HEAD_DATA-OPTIONS': case 'HEAD_TO_HEAD-OPTIONS': case 'POINTSBREAK-OPTIONS': case 'HEAD_TO_HEAD_TOP-OPTIONS':
	case 'INFOBAR_FREETEXT-OPTIONS': case 'PLAYOFFTREE-OPTIONS':
		$('#select_graphic_options_div').empty();
	
		header_text = document.createElement('h6');
		header_text.innerHTML = getGraphicTitle(which_gfx) + ' - ' + document.getElementById('which_keypress').value;;
		document.getElementById('select_graphic_options_div').appendChild(header_text);
		
		table = document.createElement('table');
		table.setAttribute('class', 'table table-bordered');
				
		tbody = document.createElement('tbody');

		table.appendChild(tbody);
		document.getElementById('select_graphic_options_div').appendChild(table);
		
		row = tbody.insertRow(tbody.rows.length);
		
		switch (whatToProcess){
			case 'PLAYOFFTREE-OPTIONS':
				header_text.innerHTML = 'PLAYOFFTREE';
								
				select = document.createElement('select');
				select.id = 'selectCatInfo';
				select.name = select.id;
			
				option = document.createElement('option');
				option.value = 'MEN';
				option.text = 'MEN';
				select.appendChild(option);
							
				option = document.createElement('option');
				option.value = 'WOMEN';
				option.text = 'WOMEN';
				select.appendChild(option);
				
				row.insertCell(cellCount).appendChild(select);
				cellCount = cellCount + 1;
				break;
			case 'INFOBAR_FREETEXT-OPTIONS':
				header_text.innerHTML = 'INFOBAR FREETEXT';
				
				select = document.createElement('select');
				select.id = 'selectH2HInfo';
				select.name = select.id;
			
				dataToProcess.forEach(function(ft,index,arr1){
					option = document.createElement('option');
					option.value = ft.order;
					option.text = ft.prompt ;
					select.appendChild(option);
				});
				
				row.insertCell(cellCount).appendChild(select);
				cellCount = cellCount + 1;
				break;
			case 'POINTSBREAK-OPTIONS':
				header_text.innerHTML = 'POINTSBREAK';
				
				select = document.createElement('select');
				select.id = 'selectH2HInfo';
				select.name = select.id;
			
				option = document.createElement('option');
				option.value = match_data.homeTeamId;
				option.text = match_data.homeTeam.teamName4;
				select.appendChild(option);
							
				option = document.createElement('option');
				option.value = match_data.awayTeamId;
				option.text = match_data.awayTeam.teamName4;
				select.appendChild(option);
				
				row.insertCell(cellCount).appendChild(select);
				cellCount = cellCount + 1;
				break;
			case 'HEAD_TO_HEAD-OPTIONS': case 'HEAD_TO_HEAD_TOP-OPTIONS':
				header_text.innerHTML = 'HEAD TO HEAD';
				
				select = document.createElement('select');
				select.id = 'selectH2HInfo';
				select.name = select.id;
			
				option = document.createElement('option');
				option.value = 'FIVE';
				option.text = 'Points 5 Min';
				select.appendChild(option);
							
				option = document.createElement('option');
				option.value = 'TEN';
				option.text = 'Points 10 Min';
				select.appendChild(option);
				
				option = document.createElement('option');
				option.value = 'ALL_OUT';
				option.text = 'All Out Points';
				select.appendChild(option);
				
				option = document.createElement('option');
				option.value = 'BOUNS_POINTS';
				option.text = 'Bouns Points';
				select.appendChild(option);
				
				option = document.createElement('option');
				option.value = 'RAID_POINTS';
				option.text = 'Raid Points';
				select.appendChild(option);
				
				option = document.createElement('option');
				option.value = 'UNSUCCESSFUL_RAIDS';
				option.text = 'Unsuccessful Raids';
				select.appendChild(option);
				
				option = document.createElement('option');
				option.value = 'SUCCESSFUL_RAIDS';
				option.text = 'successful Raids';
				select.appendChild(option);
				
				option = document.createElement('option');
				option.value = 'SUPER_RAIDS';
				option.text = 'Super Raid';
				select.appendChild(option);
				
				option = document.createElement('option');
				option.value = 'TACKLE_POINTS';
				option.text = 'Tackle Points';
				select.appendChild(option);
							
				option = document.createElement('option');
				option.value = 'UNSUCCESSFUL_TACKLES';
				option.text = 'Unsuccessful Tackles';
				select.appendChild(option);
				
				option = document.createElement('option');
				option.value = 'SUCCESSFUL_TACKLES';
				option.text = 'successful Tackles';
				select.appendChild(option);
				
				option = document.createElement('option');
				option.value = 'SUPER_TACKLE';
				option.text = 'Super Tackle';
				select.appendChild(option);
				
				row.insertCell(cellCount).appendChild(select);
				cellCount = cellCount + 1;
				break;
			case 'IDENT-OPTIONS': case 'IDENT_HEAD_DATA-OPTIONS':
				switch (whatToProcess){
					case 'IDENT-OPTIONS': 
						header_text.innerHTML = 'INFOBAR IDENT';
						break;
					case 'IDENT_HEAD_DATA-OPTIONS':
						header_text.innerHTML = 'IDENT DATA';
						break;
				}
				
				select = document.createElement('select');
				select.id = 'selectIdentInfo';
				select.name = select.id;
			
				option = document.createElement('option');
				option.value = 'MATCH_VENUE';
				option.text = 'MatchName/Venue';
				select.appendChild(option);
							
				option = document.createElement('option');
				option.value = 'RESULT';
				option.text = 'Result';
				select.appendChild(option);
				
				row.insertCell(cellCount).appendChild(select);
				cellCount = cellCount + 1;
				break;
		}
		
		option = document.createElement('input');
		option.type = 'button';
		
		switch (whatToProcess){
			case 'PLAYOFFTREE-OPTIONS':
				option.name = 'populate_playofftree_btn';
				option.value = 'Populate Play';
				break;
			case 'IDENT-OPTIONS':
				option.name = 'populate_infobar_ident_btn';
				option.value = 'Populate Ident';
				break;
			case 'IDENT_HEAD_DATA-OPTIONS':
				option.name = 'populate_infobar_ident_data_btn';
				option.value = 'Ident Data';
				break;
			case 'HEAD_TO_HEAD-OPTIONS':
				option.name = 'populate_infobar_h2h_btn';
				option.value = 'H2H Data';
				break;
			case 'HEAD_TO_HEAD_TOP-OPTIONS':
				option.name = 'populate_infobar_h2h_top_btn';
				option.value = 'H2H Data TOP';
				break;
			case 'POINTSBREAK-OPTIONS':
				option.name = 'populate_infobar_pb_btn';
				option.value = 'PointsBreak Data';
				break;
			case 'INFOBAR_FREETEXT-OPTIONS':
				option.name = 'populate_infobar_ft_btn';
				option.value = 'FreeText Data';
				break;
			
		}
	    option.id = option.name;
	    option.setAttribute('onclick','processUserSelection(this)');
	    option.addEventListener('click', function() {
   			this.blur();
		});
	    
	    
	    div = document.createElement('div');
	    div.append(option);
	    

		option = document.createElement('input');
		option.type = 'button';
		option.name = 'cancel_graphics_btn';
		option.id = option.name;
		option.value = 'Cancel';
		option.setAttribute('onclick','processUserSelection(this)');
	    div.append(option);

	    row.insertCell(cellCount).appendChild(div);
	    cellCount = cellCount + 1;
		
		document.getElementById('select_graphic_options_div').style.display = '';
		break;

	case 'LOAD_EVENTS':
		
		$('#select_event_div').empty();
		
		if (dataToProcess)
		{
			table = document.createElement('table');
			table.setAttribute('class', 'table table-bordered');
			tbody = document.createElement('tbody');
			
			table.appendChild(tbody);
			document.getElementById('select_event_div').appendChild(table);

			row = tbody.insertRow(tbody.rows.length);
			header_text = document.createElement('h6');
			header_text.id = 'match_time_hdr';
			header_text.innerHTML = 'Match Time: 00:00';
			header_text.style.fontSize = '14px';
			header_text.style.fontWeight = 'bold';
			row.insertCell(0).appendChild(header_text);
			
			header_text = document.createElement('h6');
			header_text.id = 'Which_key';
			if(document.getElementById('which_keypress').value == 1){
				header_text.innerHTML = 'TEAM - ' + dataToProcess.homeTeam.teamName1;
			}else if(document.getElementById('which_keypress').value == 2){
				header_text.innerHTML = 'TEAM - ' + dataToProcess.awayTeam.teamName1;
			}
			header_text.style.fontSize = '14px';
			header_text.style.fontWeight = 'bold';
			row.insertCell(1).appendChild(header_text);
			
			table = document.createElement('table');
			table.setAttribute('class', 'table table-bordered');
			thead = document.createElement('thead');
			tbody = document.createElement('tbody');
			tr = document.createElement('tr');
			
			if(dataToProcess.api_Match != null){
					for (var j = 0; j <= 1; j++) {
				    th = document.createElement('th'); // Column
					th.scope = 'col';
				    switch (j) {
					case 0:
					    th.innerHTML = dataToProcess.homeTeam.teamName1 + ' : TOTAL POINTS - ' + dataToProcess.api_Match.homeTeamStats.points[0].totalPoints ;
						break;
					case 1:
						th.innerHTML = dataToProcess.awayTeam.teamName1 + ' :  TOTAL POINTS - ' + dataToProcess.api_Match.awayTeamStats.points[0].totalPoints ;
						break;
					}	
					tr.appendChild(th);
				}
			}
			
			thead.appendChild(tr);
			table.appendChild(thead);
			document.getElementById('select_event_div').appendChild(table);
			
			if(dataToProcess.api_Match != null){
					
				tbody = document.createElement('tbody');
				for(var i = 0; i < 1; i++) {
					row = tbody.insertRow(tbody.rows.length);
					for(var j = 1; j <= 2; j++) {
						text = document.createElement('text');
						text.style.fontSize = "18px";
						switch(j){
						case 1:
							text.innerHTML = "TACKLES : " + dataToProcess.api_Match.homeTeamStats.points[0].tackle_points[0].totalTacklePoints + 
											 " | RAID : " + dataToProcess.api_Match.homeTeamStats.points[0].raid_points[0].totalRaidPoints +
											 " | BOUNS : " + dataToProcess.api_Match.homeTeamStats.points[0].raid_points[0].raidBounsPoints + 
											 " | ALL OUT : " + dataToProcess.api_Match.homeTeamStats.points[0].all_out_points ;
							break;
						case 2:
							text.innerHTML = "TACKLES : " + dataToProcess.api_Match.awayTeamStats.points[0].tackle_points[0].totalTacklePoints + 
											 " | RAID : " + dataToProcess.api_Match.awayTeamStats.points[0].raid_points[0].totalRaidPoints +
											 " | BOUNS : " + dataToProcess.api_Match.awayTeamStats.points[0].raid_points[0].raidBounsPoints + 
											 " | ALL OUT : " + dataToProcess.api_Match.awayTeamStats.points[0].all_out_points ;
							break;
						}
						
						row.insertCell(j-1).appendChild(text);
					}
				}
				table.appendChild(tbody);
				document.getElementById('select_event_div').appendChild(table);
			}
			
			
			table = document.createElement('table');
			table.setAttribute('class', 'table table-bordered');
			thead = document.createElement('thead');
			tbody = document.createElement('tbody');
			tr = document.createElement('tr');
			for (var j = 0; j <= 3; j++) {
			    th = document.createElement('th'); // Column
				th.scope = 'col';
			    switch (j) {
				case 0:
				    th.innerHTML = dataToProcess.homeTeam.teamName1 + ': ' + dataToProcess.homeTeamScore ;
				    if (document.getElementById('which_keypress').value == 1) {
		               th.classList.add('highlight');
		            }
					break;
				case 1:
					th.innerHTML = dataToProcess.homeTeam.teamName4 + '- SUBS ' ;
					if (document.getElementById('which_keypress').value == 1) {
		               th.classList.add('highlight');
		            }
					break;
				case 2:
					th.innerHTML = dataToProcess.awayTeam.teamName1 + ': ' + dataToProcess.awayTeamScore ;
					if (document.getElementById('which_keypress').value == 2) {
		               th.classList.add('highlight');
		            }
					break;
				case 3:
					th.innerHTML = dataToProcess.awayTeam.teamName4 + '- SUBS ' ;
					if (document.getElementById('which_keypress').value == 2) {
		               th.classList.add('highlight');
		            }
					break;
				}
			    tr.appendChild(th);
			}
			thead.appendChild(tr);
			table.appendChild(thead);
			document.getElementById('select_event_div').appendChild(table);
			
			tbody = document.createElement('tbody');
			
			max_cols = dataToProcess.homeSquad.length;
			if(dataToProcess.homeSquad.length < dataToProcess.awaySquad.length) {
				max_cols = dataToProcess.awaySquad.length;
			}else if(dataToProcess.homeSquad.length < dataToProcess.homeSubstitutes.length){
				max_cols = dataToProcess.homeSubstitutes.length;
			}else if(dataToProcess.homeSquad.length < dataToProcess.awaySubstitutes.length){
				max_cols = dataToProcess.awaySubstitutes.length;
			}
			
			for(var i = 0; i <= max_cols - 1; i++) {
				row = tbody.insertRow(tbody.rows.length);
				for(var j = 1; j <= 4; j++) {
					anchor = document.createElement('a');
					anchor.style.fontSize = "18px";
					switch(j){
					case 1:
						if(i < dataToProcess.homeSquad.length){
							anchor.name = 'homePlayers';
							anchor.id = 'homePlayer_' + dataToProcess.homeSquad[i].playerId;
							anchor.value = dataToProcess.homeSquad[i].playerId + ',' + dataToProcess.homeTeamId;
							anchor.innerHTML = dataToProcess.homeSquad[i].jersey_number + ': ' + dataToProcess.homeSquad[i].full_name ;
							console.log(dataToProcess.api_Match);
							if(dataToProcess.api_Match != null){
								anchor.style.color = getPlayerMatchStats(dataToProcess.api_Match.homeTeamStats.playerStats, 
									dataToProcess.homeSquad[i].playerAPIId);	
							}
							//anchor.style.color = getPlayerMatchStats(dataToProcess.api_Match.homeTeamStats.playerStats, dataToProcess.homeSquad[i].playerAPIId);
						}
						break;
					case 2:
						if(i < dataToProcess.homeSubstitutes.length){
							anchor.name = 'homeSubstitutes';
							anchor.id = 'homeSubstitute_' + dataToProcess.homeSubstitutes[i].playerId;
							anchor.value = dataToProcess.homeSubstitutes[i].playerId + ',' + dataToProcess.homeTeamId;
							anchor.innerHTML = dataToProcess.homeSubstitutes[i].jersey_number + ': ' + dataToProcess.homeSubstitutes[i].full_name;
							if(dataToProcess.api_Match != null){
								anchor.style.color = getPlayerMatchStats(dataToProcess.api_Match.homeTeamStats.playerStats,
									dataToProcess.homeSubstitutes[i].playerAPIId);
							}
							//anchor.style.color = getPlayerMatchStats(dataToProcess.api_Match.homeTeamStats.playerStats,dataToProcess.homeSubstitutes[i].playerAPIId);
						}
						break;
						
					case 3:
						if(i < dataToProcess.awaySquad.length){
							anchor.name = 'awayPlayers';
							anchor.id = 'awayPlayer_' + dataToProcess.awaySquad[i].playerId;
							anchor.value = dataToProcess.awaySquad[i].playerId + ',' + dataToProcess.awayTeamId;
							anchor.innerHTML = dataToProcess.awaySquad[i].jersey_number + ': ' + dataToProcess.awaySquad[i].full_name ;
							if(dataToProcess.api_Match != null){
								anchor.style.color = getPlayerMatchStats(dataToProcess.api_Match.awayTeamStats.playerStats,
								dataToProcess.awaySquad[i].playerAPIId);
							}
							//anchor.style.color = getPlayerMatchStats(dataToProcess.api_Match.awayTeamStats.playerStats,dataToProcess.awaySquad[i].playerAPIId);
						}
						break;
					case 4:
						if(i < dataToProcess.awaySubstitutes.length){
							anchor.name = 'awaySubstitutes';
							anchor.id = 'awaySubstitute_' + dataToProcess.awaySubstitutes[i].playerId;
							anchor.value = dataToProcess.awaySubstitutes[i].playerId + ',' + dataToProcess.awayTeamId;
							anchor.innerHTML = dataToProcess.awaySubstitutes[i].jersey_number + ': ' + dataToProcess.awaySubstitutes[i].full_name;
							if(dataToProcess.api_Match != null){
								anchor.style.color = getPlayerMatchStats(dataToProcess.api_Match.awayTeamStats.playerStats,
									dataToProcess.awaySubstitutes[i].playerAPIId);
							}
							//anchor.style.color = getPlayerMatchStats(dataToProcess.api_Match.awayTeamStats.playerStats,dataToProcess.awaySubstitutes[i].playerAPIId);
						}
						break;
					}
					anchor.style.cursor = 'pointer';
					anchor.setAttribute('onclick','processUserSelection(this);');
					row.insertCell(j - 1).appendChild(anchor)
				}
			}							

			table.appendChild(tbody);
			document.getElementById('select_event_div').appendChild(table);
			
		}
		break;
	}
}
function removeSelectDuplicates(select_id)
{
	var this_list = {};
	$("select[id='" + select_id + "'] > option").each(function () {
	    if(this_list[this.text]) {
	        $(this).remove();
	    } else {
	        this_list[this.text] = this.value;
	    }
	});
}
function checkEmpty(inputBox,textToShow) {

	var name = $(inputBox).attr('id');
	
	document.getElementById(name + '-validation').innerHTML = '';
	document.getElementById(name + '-validation').style.display = 'none';
	$(inputBox).css('border','');
	if(document.getElementById(name).value.trim() == '') {
		$(inputBox).css('border','#E11E26 2px solid');
		document.getElementById(name + '-validation').innerHTML = textToShow + ' required';
		document.getElementById(name + '-validation').style.display = '';
		document.getElementById(name).focus({preventScroll:false});
		return false;
	}
	return true;	
}	
