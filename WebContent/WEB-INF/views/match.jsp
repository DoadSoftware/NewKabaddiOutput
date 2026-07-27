<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<!DOCTYPE html>
<html>
<head>
  <meta charset="utf-8" name="viewport" content="width=device-width, initial-scale=1">
  <title>Kabaddi</title>
  <link rel="stylesheet" href="<c:url value='/webjars/bootstrap/5.3.8/css/bootstrap.min.css'/>">
  <script src="<c:url value='/webjars/jquery/3.7.1/jquery.min.js'/>"></script>
  <script src="<c:url value='/webjars/bootstrap/5.3.8/js/bootstrap.bundle.min.js'/>"></script>
  <script src="<c:url value='/resources/javascript/index.js'/>"></script>  

  <script type="text/javascript">
    
  $(document).on("keydown", function(e){
	  
	  if($('#waiting_modal').hasClass('show')) {
		  e.cancelBubble = true;
		  e.stopImmediatePropagation();
    	  e.preventDefault();
		  return false;
	  }
	  
      var evtobj = window.event? event : e;
      
      switch(e.target.tagName.toLowerCase())
      {
      case "input": case "textarea":
    	 break;
      default:
    	  e.preventDefault();
	      var whichKey = '';
		  var validKeyFound = false;
	    
	      if(evtobj.ctrlKey) {
	    	  whichKey = 'Control';
	      }
	      if(evtobj.altKey) {
	    	  if(whichKey) {
	        	  whichKey = whichKey + '_Alt';
	    	  } else {
	        	  whichKey = 'Alt';
	    	  }
	      }
	      if(evtobj.shiftKey) {
	    	  if(whichKey) {
	        	  whichKey = whichKey + '_Shift';
	    	  } else {
	        	  whichKey = 'Shift';
	    	  }
	      }
	      
		  if(evtobj.keyCode) {
	    	  if(whichKey) {
	    		  if(!whichKey.includes(evtobj.key)) {
	            	  whichKey = whichKey + '_' + evtobj.key;
	    		  }
	    	  } else {
	        	  whichKey = evtobj.key;
	    	  }
		  }
		  validKeyFound = false;
		  if (whichKey.includes('_')) {
			  whichKey.split("_").forEach(function (this_key) {
				  switch (this_key) {
				  case 'Control': case 'Shift': case 'Alt':
					break;
				  default:
					validKeyFound = true;
					break;
				  }
			  });
		   } else {
			  if(whichKey != 'Control' && whichKey != 'Alt' && whichKey != 'Shift') {
				  validKeyFound = true;
			  }
		   }
			  
		   if(validKeyFound == true) {
			   console.log('whichKey = ' + whichKey);
			   processUserSelectionData('LOGGER_FORM_KEYPRESS',whichKey);
		   }
	      }
	  }); 
  var isMatchPolling = false;
  setInterval(() => {
  	if (isMatchPolling) { return; }
  	isMatchPolling = true;
  	processKabaddiProcedures('READ-MATCH-AND-POPULATE');
  }, 1000);
  </script>  
  <style>
  		body{
	      font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
	      font-weight: bold;
	      font-size: 20px;
  		}
        /* 3D Button Styles */
        .btn-3d {
            position: relative;
            display: inline-block;
            margin: 10px;
            padding: 10px 20px;
            font-size: 24px;
            color: #fff;
            text-align: center;
            text-decoration: none;
            background-color: #40bf2a;
            border: none;
            border-radius: 10px;
            box-shadow: 0 5px #0056b3;
            transition: all 0.3s ease;
        }
        
        .highlight {
		    background-color: #ffd54f; /* or whatever fits your UI */
		    font-weight: bold;
		}

        .btn-3d-secondary {
            background-color: #ff001e;
            box-shadow: 0 5px #545b62;
        }

        .btn-3d:active {
            box-shadow: 0 2px #0056b3;
            transform: translateY(3px);
        }

        .btn-3d-secondary:active {
            box-shadow: 0 2px #545b62;
            transform: translateY(3px);
        }

       .modal-dialog {
            max-width: 100%; /* Full width */
            width: 100%;
            max-height: 100%; /* Full height */
            height: 100%;
            padding: 10px; /* Padding around the modal */
            margin: 0; /* Remove default margin */
        }

        .modal-content {
            height: 100%; /* Full height */
            display: flex;
            flex-direction: column;
        }

        .modal-body {
            flex: 1;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 0;
        }

        .modal-body img {
            max-width: 100%;
            max-height: 100%;
            object-fit: contain;
            z-index: 1000; 
        }

        .modal-footer {
            justify-content: center;
        }
        form {
            height: 100%; 
        }
        .header-container {
		  background-color: #0080FE;
		  color: white;
		  padding: 0.1em 0.1em;
		  display: flex;
		  align-items: center;
		  justify-content: space-between;
		  top: 10px;
		  left: 0;
		  width: calc(100% - 2em);
		  height:4em;
		  z-index: 1000;
		  margin-left: 1em;
		  box-shadow: 10px 4px 4px #9AA2A2;
		  flex-wrap: wrap;
		  overflow: hidden;
		}
		
		.header-container img {
		  max-width: 80px;
		  height: auto;
		  margin-right: 1em;
		  flex-shrink: 0;
		}
		
		.header-container h2 {
		  margin: 0;
		  font-family: 'Arial Black', sans-serif;
		  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
		  font-size: clamp(1.6em, 4vw, 3em);
		  text-transform: uppercase;
		  letter-spacing: 2px;
		  white-space: nowrap;
		  overflow: hidden;
		  text-overflow: ellipsis;
		  flex: 1;
		  min-width: 0; /* Important for ellipsis to work with flex */
		  text-align: center;
		}
		
	  .initialise-heading {
		  text-align: center;
		  text-transform: uppercase;
		  font-weight: bold;
		  font-size: 4em;
		  font-family: 'Arial Black', sans-serif;
		  color: #fff;
		  text-shadow:
		    2px 2px 0 #000,
		    4px 4px 0 #2E008B,
		    6px 6px 8px rgba(0, 0, 0, 0.7);
		  background: linear-gradient(90deg, #FF00FF, #00FFFF, #FFFF00);
		  -webkit-background-clip: text;
		  -webkit-text-fill-color: transparent;
		  margin-top: 40px;
		}
		a{
		 font-size: 1.5em;
		 text-transform: uppercase;
		 font-weight: bold;
		}
    </style>
</head>
</head>
<body>
<div class="header-container">
    <img src="<c:url value='/resources/Images/Design.jpg'/>" alt="Logo">
    <h2>DESIGN ON A DIME</h2>
  </div>
<!-- <body onload="afterPageLoad('MATCH');"> -->
<form:form name="kabaddi_form" autocomplete="off" action="match" method="POST" enctype="multipart/form-data">
<div class="modal fade my_document_preview_modal" tabindex="-1" role="dialog" aria-labelledby="myModalLabel" aria-hidden="true"> 
  <div class="modal-dialog modal-fluid modal-notify modal-info modal-xl modal-dialog-centered" role="document">
    <!--Content-->
    <div class="modal-content" >
    <!--Footer-->
      <div class="modal-footer justify-content-center">
        <a type="button" id='modal_gfx_cancel_btn' class="btn btn-secondary btn-3d btn-3d-secondary""><i class="fas fa-times ml-1"></i>DISMISS</a>
        <a type="button" id='modal_gfx_animate_in_btn' class="btn btn-success btn-3d"><i class="fas fa-check-circle"></i>ANIMATE IN</a>
      </div>
      <!--Header-->
      <div class="modal-header">
        <p id="my_document_preview_header" class="heading lead">Modal Preview</p>
      </div>
      <!--Body-->
      <div class="modal-body" id="pdf_doc_modal_body">
      	<img id="preview_image" style="height:450px;">
      </div>
    </div>
    <!--/.Content-->
  </div>  
</div>
<div class="content py-5" style="background-color: #EAE8FF; color: #2E008B; padding-top: 100px;">
  <div class="container">
	<div class="row">
	 <div class="col-12">
       <span class="anchor"></span>
         <div class="card card-outline-secondary">
           <div class="card-header">
			  <div class="form-group row row-bottom-margin ml-2" style="margin-bottom:5px;">
	          </div>
           </div>
          <div class="card-body">
          <div id="select_graphic_options_div" style="display:none;">
			  </div>
			  <div class="panel-group" id="match_configuration">
			    <div class="panel panel-default">
			      <div class="panel-heading">
			        <h5 class="panel-title">
			          <a data-bs-toggle="collapse" href="#load_setup_match">Configuration</a>
			        </h5>
			      </div>
			      <div id="load_setup_match" class="panel-collapse collapse">
					<div class="panel-body">
					    <div class="col-sm-8 col-md-8">
						    <label for="select_kabaddi_matches" class="col-sm-5 col-form-label text-left">Select KABADDI Match</label>
						      <select id="select_kabaddi_matches" name="select_kabaddi_matches" 
						      		class="browser-default custom-select custom-select-sm">
									<c:forEach items = "${match_files}" var = "match">
							          <option value="${match.name}">${match.name}</option>
									</c:forEach>
						      </select>
						    <button style="background-color:#2E008B;color:#FEFEFE; font-size: 20px;" class="btn btn-sm" type="button"
						  		name="load_match_btn" id="load_match_btn" onclick="processUserSelection(this)">
						  		<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true" style="display:none"></span>
						  		<i class="fas fa-download"></i> Load Match</button>
					    </div>
				    </div>
			      </div>
			    </div>
			  </div> 
		    <div class="form-group row row-bottom-margin ml-2" style="margin-bottom:5px;">
	    		<div class="custom-toggle">
		        	<label for="audioOnOrOff">
		            	<i class="fas fa-volume-up"></i> Audio
		            	<input type="checkbox" id="audioOnOrOff" name="audioOnOrOff" onclick="processUserSelection(this)">
		            	<span class="slider"></span>
		        	</label>
		        	<label for="apiOnOrOff">
		            	<i class="fas fa-volume-up"></i> API
		            	<input type="checkbox" id="apiOnOrOff" name="apiOnOrOff" onclick="processUserSelection(this)">
		            	<span class="slider"></span>
		        	</label>
		    	</div>
			  <div id="select_event_div" style="display:none;"></div>
			  <div id="kabaddi_div" style="display:none;"></div>
           </div>
          </div>
         </div>
       </div>
    </div>
  </div>
 </div>
 <input type="hidden" id="which_keypress" name="which_keypress" value="${which_keypress}"/>
 <input type="hidden" id="selected_player_id" name="selected_player_id"></input>
 <input type="hidden" name="selectedBroadcaster" id="selectedBroadcaster" value="${session_selected_broadcaster}"/>
 <input type="hidden" name="selectedPreview" id="selectedPreview" value="${session_selected_preview}"/>
 <input type="hidden" id="matchFileTimeStamp" name="matchFileTimeStamp" value="${session_match.matchFileTimeStamp}"></input>
</form:form>
</body>
</html>