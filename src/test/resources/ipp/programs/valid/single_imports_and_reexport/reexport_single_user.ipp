// Module reexport_single_user – imports a re-exported declaration and hides it in inner scopes (spec 12.3)
// stage: M7
import helper from "facade.ipp";

class FieldHolder {
  export i32 helper = 10;

  fn i32 readField() {
    return helper;
  }
}

class MethodHolder {
  fn i32 helper() {
    return 20;
  }

  fn i32 callMethod() {
    return helper();
  }
}

fn i32 withParam(i32 helper) {
  return helper;
}

fn i32 withLocal() {
  i32 helper = 30;
  return helper;
}

export fn i32 run() {
  FieldHolder fh = new FieldHolder();
  MethodHolder mh = new MethodHolder();
  return helper() + fh.readField() + mh.callMethod() + withParam(4) + withLocal();
}
