import axios from "axios";
import { useNavigate } from "react-router-dom"

const axiosInstance = axios.create({
    withCredentials:true,
    baseURL: import.meta.env.VITE_BACKEND_URL || "http://localhost:8080/",
    headers: {
        "Accept": "application/json",
        "Content-Type": "application/json"
    }
});

//Axios interceptor hook
export const useAxiosInterceptor = () => {
    //const { logout } = useAuth();
    const navigate = useNavigate();

    axiosInstance.interceptors.response.use((res) => {
        return res;
    }, (err) => {
        if(err.status === 500){
            console.error("Internal server error: ",err);
            navigate("/500",{ replace: true});
        }
        return Promise.reject(err);
    });
}

export default axiosInstance;