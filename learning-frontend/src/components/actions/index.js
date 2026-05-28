export const addToCart = (
  course
) => {
  return {
    type: "ADD_TO_CART",
    payload: course,
  };
};

export const removeCart = (
  id
) => {
  return {
    type: "REMOVE_CART",
    payload: id,
  };
};

export const clearCart = () => {
  return {
    type: "CLEAR_CART",
  };
};