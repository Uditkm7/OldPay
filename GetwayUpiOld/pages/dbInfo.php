<?php
error_reporting(0);
date_default_timezone_set('Asia/Kolkata');

function connect_database() {
	$fetchType = "array";
	$dbHost    = "localhost";
	$dbLogin   = "u938894117_GetwayUpi";
	$dbPwd     = "t0HVIu>|";
	$dbName    = "u938894117_GetwayUpi";
	$con       = mysqli_connect($dbHost, $dbLogin, $dbPwd, $dbName);
	if (!$con) {
		die("Database Connection failes" . mysqli_connect_errno());
	}
	return ($con);
}

// Database configuration
define('DB_HOST', 'localhost');
define('DB_USERNAME', 'u938894117_GetwayUpi');
define('DB_PASSWORD', 't0HVIu>|');
define('DB_NAME', 'u938894117_GetwayUpi');
?>