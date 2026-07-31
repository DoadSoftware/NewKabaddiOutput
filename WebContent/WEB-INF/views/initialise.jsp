<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<!DOCTYPE html>
<html>
<head>
  <meta charset="utf-8" name="viewport" content="width=device-width, initial-scale=1">
  <title>Initialise Screen</title>
	<link rel="stylesheet" href="<c:url value='/webjars/bootstrap/5.3.8/css/bootstrap.min.css'/>">
	<script src="<c:url value='/webjars/jquery/3.7.1/jquery.min.js'/>"></script>
	<script src="<c:url value='/webjars/bootstrap/5.3.8/js/bootstrap.bundle.min.js'/>"></script>
	<script src="<c:url value='/resources/javascript/index.js'/>"></script>  
  
  <style>
    body {
      background-color: #FFCCCC;
      font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
      font-weight: bold;
      font-size: 20px;
    }

    .container {
      margin-top: 50px;
      padding-top: 160px;
    }

    .card {
      background: #fff;
      border-radius: 10px;
      box-shadow: 0 0 15px rgba(0,0,0,0.1);
      padding: 25px;
    }

    h3 {
      color: #2E008B;
      font-weight: bold;
      text-align: center;
      margin-bottom: 30px;
    }

    label {
      font-weight: 600;
      color: #2E008B;
    }

    select.form-control,
    input.form-control {
      font-size: 18px;
    }

    .form-group {
      margin-bottom: 20px;
    }

    .btn-custom {
      background-color: #2E008B;
      color: #FEFEFE;
      width: 20%;
      font-weight: bold;
    }

    .table td {
      border-color: #ccc;
      padding: 10px;
    }
.header-container {
    background-color: #0080FE;
    color: white;
    padding: 3px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    position: fixed;
    top: 10px;
    left: 0;
    width: calc(100% - 72px);
    z-index: 1000; /* Ensure header is above other content */
    margin-left: 34px;
    box-shadow: 10px 4px 4px #9AA2A2;
  }
  .header-container img {
    max-width: 140px;
    max-height: 97px;
    width: calc(100% - 40px);
    margin-right: 10px;
    top: 0;
    bottom: 0;
    left: 0;
    
  }

  .header-container h2 {
	  margin: 0;
	  font-family: 'Arial Black', sans-serif;
	  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
	  font-size: calc(1.5rem + 2.5vw); /* scales with screen size */
	  text-transform: uppercase;
	  letter-spacing: 3px;
	  white-space: nowrap;
	  margin-left: auto;
	  text-align: center;
	  margin-right: calc(30% + 4vw); /* responsive margin */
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
  </style>
</head>
<body>
<div class="header-container">
    <img src="<c:url value='/resources/Images/Design.jpg'/>" alt="Logo">
    <h2>DESIGN ON A DIME</h2>
  </div>
<form:form name="initialise_form" autocomplete="off" action="match" method="POST">
  <div class="container">
    <div class="card">
      <h2 style = "text-transform: uppercase;font-weight: bold;font-size: 2em;text-align: center;color: #2E008B;">Initialise</h2>

      <div id="initialise_div" style="display:none;"></div>

      <div class="form-group row">
        <label class="col-sm-5 col-form-label">Select Configuration</label>
        <div class="col-sm-7">
          <select id="select_configuration_file" name="select_configuration_file"
            class="form-control" onchange="processUserSelection(this)">
            <option value=""></option>
            <c:forEach items="${configuration_files}" var="config">
              <option value="${config.name}">${config.name}</option>
            </c:forEach>
          </select>
        </div>
      </div>

      <div class="form-group row">
        <label class="col-sm-5 col-form-label">Configuration File Name</label>
        <div class="col-sm-7">
          <input type="text" id="configuration_file_name" name="configuration_file_name"
            class="form-control" />
        </div>
      </div>

      <div class="form-group row">
        <label class="col-sm-5 col-form-label">Select Broadcaster</label>
        <div class="col-sm-7">
          <select id="selectedBroadcaster" name="selectedBroadcaster" class="form-control"
            onchange="processUserSelection(this)">
            <option value="KCL">KCL</option>
            <option value="AKL">AKL</option>
            <option value="UPKL">UPKL</option>
            <option value="GIPKL">GIPKL</option>
          </select>
        </div>
      </div>

      <div class="form-group row">
        <label class="col-sm-5 col-form-label">Select Preview</label>
        <div class="col-sm-7">
          <select id="selectedPreview" name="selectedPreview" class="form-control"
            onchange="processUserSelection(this)">
            <option value="WITH">OnScreen Preview</option>
            <option value="NORMAL">Normal Preview</option>
          </select>
        </div>
      </div>
      <div class="form-group row">
        <label class="col-sm-5 col-form-label">Pre Match Name </label>
        <div class="col-sm-7">
          <input type="text" id="preMatchName" name="preMatchName" value="${session_configuration.preMatchName}"
            class="form-control" />
        </div>
      </div>
      
      <div class="table-responsive">
        <table class="table table-bordered">
          <tbody>
            <tr>
              <td>
                <label>Viz IP Address</label>
                <input type="text" id="vizIPAddress" name="vizIPAddress"
                  value="${session_configurations.ipAddress}" class="form-control" />
              </td>
              <td>
                <label>Viz Port Number</label>
                <input type="text" id="vizPortNumber" name="vizPortNumber"
                  value="${session_configurations.portNumber}" class="form-control" />
              </td>
             <td>
				    <label for="primaryVariousOptions" class="col-sm-4 col-form-label text-left">Options</label>			    
				      <select id="primaryVariousOptions" name="primaryVariousOptions" 
				      		class="browser-default custom-select custom-select-sm">
				          <option value="FULL_FRAMER_OVERLAYS">FFs & Overlays both</option>
				          <option value="OVERLAYS">Overlays Only</option>
				      </select>
			      </td>
            </tr>
            <tr>
              <td>
                <label>2nd IP</label>
                <input type="text" id="vizSecondaryIPAddress" name="vizSecondaryIPAddress"
                  value="${session_configuration.secondaryipAddress}" class="form-control" />
              </td>
              <td>
                <label>2nd Port</label>
                <input type="text" id="vizSecondaryPortNumber" name="vizSecondaryPortNumber"
                  value="${session_configuration.secondaryportNumber}" class="form-control" />
              </td>
            </tr>
          </tbody>
        </table>
      </div>
 	<button class="btn btn-custom mt-3" style="background-color:#2E008B;color:#FEFEFE;" class="btn btn-sm" type="button"
  		name="load_scene_btn" id="load_scene_btn" onclick="processUserSelection(this)">
  		<i class="fas fa-film"></i> Load Scene</button>
    </div>
  </div>
</form:form>
</body>
</html>
