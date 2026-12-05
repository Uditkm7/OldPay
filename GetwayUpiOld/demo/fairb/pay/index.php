<!DOCTYPE html>
<html>
<head>
<title>Payment Gateway - Test Demo</title>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css">
</head>
<body>
<div class="container p-4">
    
<div class="row">
    


          
<img class="img-fluid" src="https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSwvhalKwtu_UIOKGPJneHkvOgliYuSfP31SQ&usqp=CAU" alt="alternative">


</div>    
    
<div class="col-md-7 mb-2">
   

<form action="txnProcess.php" method="post">
<h4>Gateway Type:- Test Demo</h4>
<select type="text" name="gateway_type" class="form-control" required>
<option "Advanced">Paytm</option>
<option "Robotics">Phone Pe</option>
<option "Normal">Google Pay</option>
</select>   

<h4>Txn Amount:</h4>
<input type="text" name="txnAmount" value="1" class="form-control" required>
<h4>Txn Note:</h4>
<input type="text" name="txnNote" value="Test Payment" placeholder="Enter Txn Note" class="form-control" required>
<h4>Mobile No:</h4>
<input type="text" name="cust_Mobile" value="8797690941" placeholder="Enter Your Mobile"  maxlength="10" class="form-control" required>
<h4>Email:</h4>
<input type="email" name="cust_Email" value="kusratsingh@gmail.com" placeholder="Enter Your Email"  class="form-control" required><br>
<input type="submit" value="Payment" class="btn btn-primary">
</form>
</div> 

    
<div class="col-md-24 mt-5 mb-2 card p-8">    
<h2>Video Tutorial</h2>
<span>Video tutorial help to understand how to rechpay gateway work
<iframe allowfullscreen="" class="BLOG_video_class" height="230" src="https://www.youtube.com/embed/3my8Yz9OT-k" width="326" youtube-src-id="3my8Yz9OT-k"></iframe>

</span><hr>


</div>  

</div>

</div>    
</body>
</html>