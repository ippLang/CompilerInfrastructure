// Feature: pointers to objects, (@p).x and p->x (spec 7.2, 9.1)
// stage: M6

class Counter {
  i32 value = 0;

  fn increment() {
    value++;
  }
}

class Node {
  i32 value = 0;
  @Node next;

  Node(i32 v) {
    value = v;
    next = null;
  }
}

fn arrowAndDereferenceAreTheSame() {
  Counter c = new Counter();
  @Counter p = &c;
  (@p).value = 1;                  // dereference, then member access
  p->value = 2;                    // the same, shorter
  i32 v = p->value;
  (@p).increment();
  p->increment();                  // methods work the same way
}

fn chainsReadLeftToRight() {
  Node first = new Node(1);
  Node second = new Node(2);
  Node third = new Node(3);
  first.next = &second;
  second.next = &third;

  @Node n = &first;
  i32 v = n->next->next->value;    // 3
  i32 same = (@((@((@n).next)).next)).value;
}

fn walkTheList(@Node start) {
  i32 sum = 0;
  @Node n = start;
  while (n != null) {
    sum += n->value;
    n = n->next;
  }
}

fn arrowAfterIndex() {
  Counter a = new Counter();
  Counter b = new Counter();
  @Counter[] counters = { &a, &b };
  counters[1]->increment();        // index first, then ->
}

fn countDown() {
  i32 x = 3;
  while (x > 0) {
    x--;                           // "--" stands only as a statement (spec 6)
  }
}
