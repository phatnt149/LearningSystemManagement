const cartLocal =
  JSON.parse(
    localStorage.getItem("cart")
  ) || [];

const initialState = cartLocal;

export const cartReducer = (
  state = initialState,
  action
) => {
  switch (action.type) {

    case "ADD_TO_CART": {

      const exist = state.find(
        (item) =>
          item.id === action.payload.id
      );

      if (exist) {
        return state;
      }

      const newState = [
        ...state,
        action.payload,
      ];

      localStorage.setItem(
        "cart",
        JSON.stringify(newState)
      );

      return newState;
    }

    case "REMOVE_CART": {

      const newState = state.filter(
        (item) =>
          item.id !== action.payload
      );

      localStorage.setItem(
        "cart",
        JSON.stringify(newState)
      );

      return newState;
    }

    case "CLEAR_CART": {

      localStorage.removeItem(
        "cart"
      );

      return [];
    }

    default:
      return state;
  }
};