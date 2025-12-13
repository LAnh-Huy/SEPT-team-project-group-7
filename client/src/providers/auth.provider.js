import React, { createContext, useContext, useEffect, useState } from "react";
import { useSelector, useDispatch } from "react-redux";

import { useNavigate } from "react-router-dom";
import { USER_ROLES } from "../constants/user";
import { loginApi, logoutApi, registerApi, authApi } from "../api/auth/authApi";

//Create a Context for the Auth
const AuthContext = createContext();

//Create a Provider component
export const AuthProvider = ({ children }) => {
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const isAuthenticated = useSelector(state => state.user.isAuthenticated);
    const user = useSelector(state => state.user.userInfo);
    
    const [loading, setLoading] = useState(true);

    const handleLogin = async(userInfo) => {
        setLoading(true);
        try {
            const res = await loginApi(userInfo);
            if (res.status === 200){
                dispatch(loginApi(res.data));
                navigateUser(res.data.role);
            }
        }catch (err){
            if(err.response?.status === 401) {}
            console.log(err);
        } finally {
            setLoading(false);
        }
    };
    const handleLogout = async () => {
    setLoading(true);
    try {
      const res = await logoutApi();
      if (res.status === 200) {
        dispatch(logout());
      }
    } catch (err) {
      console.log(err);
    } finally {
      setLoading(false);
    }
  };
   const handleRegister = async (registerInfo) => {
    if (!validateRegisterInfo(registerInfo, showToast)) return;
    setLoading(true);
    try {
      const res = await registerApi(registerInfo);
      if (res.status === 200 || res.status === 201) {
       
        navigate("/login");
      }
    } catch (err) {
      if (err.response?.status === 409) {
        //showToast("Error", "Email or phone number already exists.", "danger");
      } else {
        //showToast("Error", "Registration failed, please try again.", "danger");
      }
      console.log(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
     const checkAuthStatus = async () => {
      setLoading(true);
      try {
        const res = await authApi();
        if (res.status === 200) {
          dispatch(login(res.data));
        }
      } catch (err) {
        if (isAuthenticated) {
          handleLogout();
        }
      } finally {
        setLoading(false);
      }
    };
    checkAuthStatus();
  }, [dispatch]);

    const navigateUser = (role) => {
    switch (role) {
      case USER_ROLES.TENANT:
        return navigate("/tenant");
      case USER_ROLES.LANDLORD:
        return navigate("/landlord");
      case USER_ROLES.PROPERTY_MANAGER:
        return navigate("/property-manager");
     case USER_ROLES.ADMIN:
        return navigate("/admin");
      default:
        return navigate("/401");
    }
  };

  return (
    <AuthContext.Provider value={{ isAuthenticated, user, loading, login: handleLogin, logout: handleLogout,
        register: handleRegister
    }}>
        {children}
    </AuthContext.Provider>
  );
};

// Create a custom hook to use the AuthContext
export const useAuth = () => useContext(AuthContext);