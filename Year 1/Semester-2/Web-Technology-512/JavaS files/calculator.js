const side1input = document.getElementById('side1');
const side2input = document.getElementById('side2');
const side3input = document.getElementById('side3');
const perimeterinput = document.getElementById('peri');
const calculatebutton = document.getElementById('calculate-button');
const resultparagraph = document.getElementById('result');

function calculateArea() {
    const side1 = parseFloat(side1input.value)
    const side2 = parseFloat(side2input.value)
    const side3 = parseFloat(side3input.value)
    const primeter = side1 + side2 + side3;
    perimeterinput.value = perimeter.toFixed(2);

    const semiPerimeter = perimeter/2;

    const area = Math.sqrt(semiPerimeter * (semiPerimeter - side1) * (semiPerimeter - side2) * (semiPerimeter - side3))

    resultparagraph.textContent = 'The area of'
}