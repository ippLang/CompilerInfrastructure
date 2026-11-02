// Feature: statements (spec 6)
// stage: M5

fn assignments() {
  i32 x = 0;
  x = 5;
  x += 2;
  x -= 1;
  x *= 3;
  x /= 2;
  x++;
  x--;
}

fn conditions(i32 temperature) {
  if (temperature < 0) {
    print("freezing");
  } else if (temperature < 20) {
    print("cool");
  } else {
    print("warm");
  }
  if (temperature == 21) {
    print("perfect");
  }
}

fn whileLoop() {
  i32 n = 10;
  while (n > 0) {
    n = n / 2;
  }
}

fn forLoops() {
  for (i32 i = 0; i < 10; i++) {
    if (i % 2 == 0) {
      continue;
    }
    if (i > 7) {
      break;
    }
  }

  i32 j = 0;
  for (; j < 3; j++) {             // empty start
  }
  for (j = 0; j < 3; ) {           // assignment as start, empty step
    j++;
  }
  for (;;) {                       // all three parts empty
    break;
  }
}
