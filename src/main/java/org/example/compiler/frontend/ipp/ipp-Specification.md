Language Specification i++ Version 1 (WIP):

Datatypes:
i8
i16
i32
i64
u8
u16
u32
u64
f32
f64

Context Scope:

class N{
  fn k(){
    print("n");
  }
}
class M{
  N n;
  fn k(){
    print("m")
  }
  //Constructor
  M(){
    n = new n();
    //This is not a function call!
    with n(k){ // Type of k is derived from outer scope of class m
      k();//Output "m"
      this.k();//Output "n" because this = n
    }
  }
}
