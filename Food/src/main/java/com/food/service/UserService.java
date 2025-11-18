package com.food.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.food.dto.UserDto;
import com.food.dto.request.UpdateUserRequest;
import com.food.entity.User;
import com.food.enums.ErrorCode;
import com.food.exception.ExceptionResponse;
import com.food.helper.getCurrentUser;
import com.food.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.tomcat.util.http.fileupload.FileUploadException;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService implements UserDetailsService {
    UserRepository userRepository;
    ModelMapper modelMapper;
    Cloudinary cloudinary;


    public User getUserById(Long userId){
        User user= userRepository.findById(userId)
                .orElseThrow(() -> new ExceptionResponse(ErrorCode.USER_NOT_FOUND));
        return user;
    }
    public UserDto getProfile(){
        User user = getCurrentUser.getCurrentUser();
        return modelMapper.map(user, UserDto.class);
    }
    public UserDto updateProfile(UpdateUserRequest request)  {
        User user = getCurrentUser.getCurrentUser();
        modelMapper.map(request, user);
        userRepository.save(user);
        return modelMapper.map(user, UserDto.class);
    }


    //admin
    public User getUserByEmail(String email){
       User user = userRepository.findUserByEmail(email);
       if(user == null){
           throw new ExceptionResponse(ErrorCode.USER_NOT_FOUND);
       }
       return user;
    }

    // them avatar o day
    public User updateUser (Long userId, UpdateUserRequest request) throws IOException {
        User user= userRepository.findById(userId)
                .orElseThrow(() -> new ExceptionResponse(ErrorCode.USER_NOT_FOUND));
        modelMapper.map(request, user);
        userRepository.save(user);
        return user;
    }

    public void deleteUser (Long userId) throws IOException {
        User user= userRepository.findById(userId)
                .orElseThrow(() -> new ExceptionResponse(ErrorCode.USER_NOT_FOUND));
        deleteAvatar(user.getAvatar());
        userRepository.deleteById(userId);

    }

    public List<User> getAll (Integer pageNo, Integer pageSize, String sortBy){
        Pageable paging = PageRequest.of(pageNo, pageSize, Sort.by(sortBy));
        Page<User> pagedResult = userRepository.findAll(paging);
        if(pagedResult.hasContent()){
            return  pagedResult.getContent();
        }else{
            return  new ArrayList<>();
        }

    }
    public String updateAvatar(MultipartFile avatarFile) throws IOException {
        User user = getCurrentUser.getCurrentUser();
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            deleteAvatar(user.getAvatar());
        }

        String newUrl = uploadAvatar(avatarFile);
        user.setAvatar(newUrl);
        userRepository.save(user);

        return newUrl;
    }

    public String uploadAvatar(MultipartFile avatarFile) throws IOException{
        User user = getCurrentUser.getCurrentUser();
        if(avatarFile.isEmpty() || avatarFile == null){
            throw new FileNotFoundException("File can not be empty");
        }
        String contentType = avatarFile.getContentType();
        if(contentType == null || !contentType.startsWith("image/")){
            throw new FileUploadException( "Invalid file format");
        }

        Map<String, Object> uploadAvatar = cloudinary.uploader().upload(
                avatarFile.getBytes(),
                ObjectUtils.asMap(
                        "resource_type", "image",
                        "folder" , "avatar",
                        "overwrite" , true,
                        "public_id", UUID.randomUUID().toString()
                )
        );
        return (String) uploadAvatar.get("secure_url");
    }

    public void deleteAvatar(String url) throws IOException{
        if(url == null || url.isEmpty()){
            return;
        }
        String[] parts = url.split("/");
        String fileName = parts[parts.length - 1];
        String publicId = "avatar/" + fileName.substring(0, fileName.lastIndexOf("."));
        cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "image"));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findByEmail(username);
        if(user == null){
            throw new ExceptionResponse(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }
}
