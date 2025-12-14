import axiosInstance from "../axiosInstance"

export const loginApi = async (userInfo: any) => {
    try {
        return await axiosInstance.post("/auth/login",userInfo);
    } catch (err){
        console.error("Failed to log in:", err);
        throw err;
    }
};

export const logoutApi = async () => {
  try {
    return await axiosInstance.post("/auth/logout");
  } catch (err) {
    console.error("Failed to log out:", err);
    throw err;
  }
};
export const registerApi = async (registerInfo: any) => {
  try {
    return await axiosInstance.post("/auth/register", registerInfo);
  } catch (err) {
    console.error("Failed to register:", err);
    throw err;
  }
};
export const authApi = async () => {
  try {
    return await axiosInstance.get("/auth");
  } catch (err) {
    console.error("Failed to get auth status:", err);
    throw err;
  }
};
export const changePasswordApi = async (req: any) => {
  try {
    return await axiosInstance.post("/auth/change-password", req);
  } catch (err) {
    console.error("Failed to update password:", err);
    throw err;
  }
};