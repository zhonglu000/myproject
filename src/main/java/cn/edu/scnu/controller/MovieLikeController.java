package cn.edu.scnu.controller;

import cn.edu.scnu.entity.Movie;
import cn.edu.scnu.entity.MovieLike;
import cn.edu.scnu.service.MovieLikeService;
import cn.edu.scnu.service.MovieService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class MovieLikeController {
    @Autowired
    private MovieLikeService movieLikeService;

    @Autowired
    public MovieService movieService;

//    @GetMapping("/movieLikes")
//    public List<MovieLike> getAllMovieLikes() {
//        return movieLikeService.getAllMovieLikes();
//    }

    @RequestMapping("/print1")
    public String getAllMovieLikes(Model model,HttpServletRequest request) {

        model.addAttribute("httpServletRequest", request);
        return "print1";
    }

    @RequestMapping("/print2")
    public String print2(Model model,HttpServletRequest request) {

        model.addAttribute("httpServletRequest", request);
        return "print2";
    }

    @GetMapping("/movieLikes")
    @ResponseBody
    public List<MovieLike> getAllMovieLikes() {
        return movieLikeService.getAllMovieLikes();
    }

    @RequestMapping("/echarts1")
    public String getAllMovieViews(HttpServletRequest request, Model model) {

        model.addAttribute("httpServletRequest", request);
        return "echarts1";
    }

    @RequestMapping("/echarts2")
    public String getAllGenreCount(HttpServletRequest request, Model model) {
        Map<String, Integer> genreCount = movieService.getMovieCountByGenre();

        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String genreCountJson = objectMapper.writeValueAsString(genreCount);
            System.out.println(genreCountJson);
            model.addAttribute("genreCount", genreCountJson);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            model.addAttribute("genreCount", "{}");
        }

        model.addAttribute("httpServletRequest", request);
        return "echarts2";
    }
}
