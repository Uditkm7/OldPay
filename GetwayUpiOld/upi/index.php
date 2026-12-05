<!DOCTYPE html>
<html lang="en">
<head>
  
  
  

<title>Image Slider</title>
<style>
  .slider {
    position: relative;
    max-width: 600px;
    margin: auto;
    overflow: hidden;
    border: 1px solid #ccc;
  }
  .slides {
    display: flex;
    transition: transform 0.5s ease;
  }
  .slide {
    min-width: 100%;
    overflow: hidden;
  }
  .slide img {
    width: 100%;
    height: auto;
  }
  .prev, .next {
    position: absolute;
    top: 50%;
    transform: translateY(-50%);
    padding: 10px;
    background-color: rgba(0, 0, 0, 0.5);
    color: #fff;
    cursor: pointer;
    z-index: 2;
  }
  .prev {
    left: 0;
  }
  .next {
    right: 0;
  }
</style>
</head>
<body>
    
    <div class="container">

<div class="slider">
  <div class="slides">
    <div class="slide"><img src="https://i0.wp.com/gamekall.com/wp-content/uploads/2024/03/20240301_1917376859026574978593542.png?fit=1280%2C720&ssl=1" alt="Image 1"></div>
    <div class="slide"><img src="https://i0.wp.com/gamekall.com/wp-content/uploads/2024/03/wp-17111235583437604883945004119272.png?fit=1999%2C1125&ssl=1" alt="Image 2"></div>
    <div class="slide"><img src="https://i0.wp.com/gamekall.com/wp-content/uploads/2024/03/20240301_1917376859026574978593542.png?fit=1280%2C720&ssl=1" alt="Image 3"></div>
  </div>
  <a class="prev" onclick="plusSlides(-1)">&#10094;</a>
  <a class="next" onclick="plusSlides(1)">&#10095;</a>
  </div>

<script>
  let slideIndex = 1;

  function showSlides() {
    let slides = document.querySelectorAll('.slide');
    if (slideIndex > slides.length) {
      slideIndex = 1;
    }
    if (slideIndex < 1) {
      slideIndex = slides.length;
    }
    for (let i = 0; i < slides.length; i++) {
      slides[i].style.display = 'none';
    }
    slides[slideIndex - 1].style.display = 'block';
  }

  function plusSlides(n) {
    slideIndex += n;
    showSlides();
  }

  showSlides();
</script>

  
  
  
  
  
  
  
  
  
  
  
  
  
  
  
  
  
  
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Payment Demo</title></title>
<style>
  body {
    font-family: Arial, sans-serif;
    margin: 0;
    padding: 0;
    background-color: #f5f5f5;
  }
  .container {
    max-width: 500px;
    margin: 50px auto;
    background-color: #fff;
    padding: 20px;
    border-radius: 5px;
    box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
  }
  h1 {
    text-align: center;
  }
  label {
    display: block;
    margin-bottom: 5px;
  }
  input[type="number"],
  input[type="email"],
  select {
    width: 100%;
    padding: 10px;
    margin-bottom: 10px;
    border: 1px solid #ccc;
    border-radius: 5px;
    box-sizing: border-box;
  }
  input[type="submit"] {
    width: 100%;
    padding: 10px;
    background-color: #007bff;
    color: #fff;
    border: none;
    border-radius: 5px;
    cursor: pointer;
  }
  input[type="submit"]:hover {
    background-color: #0056b3;
  }
  
  
  
</style>
</head>
<body>





  <h1>Payment Demo</h1>
  <form action="demo.php" method="POST">
      
   
    <label for="mobilenambar">Mobile Nambar</label>
    <input type="number" id="mobilenambar" name="mobilenambar" required>
    <br/> <br/>
    
    <label for="amount">Select Demo Amount</label>
    <select id="amount" name="amount">
      <option value="five">5</option>
      <option value="Ten">5</option>
      <option value="three">5</option>
      <option value="two">5</option>
    </select>
      


       
       
       
   
    <input type="submit" value="Payment Pay">





     



            
  </form>
</div>







</body>
</html>