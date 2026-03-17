package com.interview_prep_mm.model;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;


/**
 * Question
 *
 * @author Dawson Prewett 
 * @author Will West
 */
public class Question implements Votable {

    private String questionId;
    private String name;
    private String description;
    private QuestionType questionType;
    private ArrayList<String> tags;
    private ArrayList<String> hints;
    private Difficulty difficulty;
    private int goalTime;
    private Course course;
    private ArrayList<Topic> topics;
    private Contributor author;
    private LocalDate createdAt;
    private ArrayList<Solution> solutions;
    private ArrayList<Comment> comments;
    private int upvotes;
    private int downvotes;
    private boolean isDailyQuestion;
    private Solution officialSolution;
    private ArrayList<String> choices;
    private int correctAnswerIndex;
    private String template;
    private ArrayList<String> blanks;
    private String imagePath;
    private File picture;
    private ArrayList<Section> sections;
    private HashMap<User, Integer> userVotes = new HashMap<>();

    public Question(String questionId, String name, String description, QuestionType questionType,
            ArrayList<String> tags, ArrayList<String> hints, Difficulty difficulty,
            int goalTime, Course course, ArrayList<Topic> topics, Contributor author,
            LocalDate createdAt, ArrayList<Solution> solutions, ArrayList<Comment> comments,
            int upvotes, int downvotes, boolean isDailyQuestion, Solution officialSolution,
            ArrayList<String> choices, int correctAnswerIndex, String template,
            ArrayList<String> blanks) {
        this.questionId = questionId;
        this.name = name;
        this.description = description;
        this.questionType = questionType;
        this.tags = tags;
        this.hints = hints;
        this.difficulty = difficulty;
        this.goalTime = goalTime;
        this.course = course;
        this.topics = topics;
        this.author = author;
        this.createdAt = createdAt;
        this.solutions = solutions;
        this.comments = comments;
        this.upvotes = upvotes;
        this.downvotes = downvotes;
        this.isDailyQuestion = isDailyQuestion;
        this.officialSolution = officialSolution;
        this.choices = choices;
        this.correctAnswerIndex = correctAnswerIndex;
        this.template = template;
        this.blanks = blanks;
    }

    public Question(String name, String description, QuestionType questionType,
            ArrayList<String> tags, ArrayList<String> hints, Difficulty difficulty,
            int goalTime, Course course, ArrayList<Topic> topics, Contributor author) {
        this.name = name;
        this.description = description;
        this.questionType = questionType;
        this.tags = tags;
        this.hints = hints;
        this.difficulty = difficulty;
        this.goalTime = goalTime;
        this.course = course;
        this.topics = topics;
        this.author = author;
        this.questionId = String.valueOf(new Random().nextInt(Integer.MAX_VALUE));
        this.createdAt = LocalDate.now();
        this.solutions = new ArrayList<>();
        this.comments = new ArrayList<>();
        this.upvotes = 0;
        this.downvotes = 0;
        this.isDailyQuestion = false;
        this.choices = new ArrayList<>();
        this.correctAnswerIndex = -1;
        this.template = "";
        this.blanks = new ArrayList<>();
        this.sections = new ArrayList<>();
    }

    //temp constructor for DataLoader testing
    public Question(String questionId, String name, String description, QuestionType questionType,
        Difficulty difficulty, int goalTime, Course course, LocalDate createdAt,
        int upvotes, int downvotes, boolean isDailyQuestion, ArrayList<Comment> comments,
        ArrayList<String> tags, ArrayList<String> hints, ArrayList<Topic> topics) {
        this.questionId = questionId;
        this.name = name;
        this.description = description;
        this.questionType = questionType;
        this.difficulty = difficulty;
        this.goalTime = goalTime;
        this.course = course;
        this.createdAt = createdAt;
        this.upvotes = upvotes;
        this.downvotes = downvotes;
        this.isDailyQuestion = isDailyQuestion;
        this.tags = new ArrayList<>();
        this.hints = new ArrayList<>();
        this.topics = new ArrayList<>();
        this.solutions = new ArrayList<>();
        this.comments = new ArrayList<>();
        this.choices = new ArrayList<>();
        this.blanks = new ArrayList<>();
        this.sections = new ArrayList<>();
        this.correctAnswerIndex = -1;
        this.template = "";
        this.author = null;
        this.officialSolution = null;
        this.comments = comments;
        this.tags = tags;
        this.hints = hints;
        this.topics = topics;
    }

    public void addTag(String tag) {
        if (tags == null) {
            tags = new ArrayList<>();
        }
        tags.add(tag);
    }

    public void removeTag(String tag) {
        if (tags != null) {
            tags.remove(tag);
        }
    }

    public void addHint(String hint) {
        if (hints == null) {
            hints = new ArrayList<>();
        }
        hints.add(hint);
    }

    public void addTopic(Topic topic) {
        if (topics == null) {
            topics = new ArrayList<>();
        }
        if (!topics.contains(topic)) {
            topics.add(topic);
        }
    }

    public void addSolution(Solution solution) {
        if (solutions == null) {
            solutions = new ArrayList<>();
        }
        if (!solutions.contains(solution)) {
            solutions.add(solution);
        }
    }

    public void removeSolution(Solution solution) {
        if (solutions != null) {
            solutions.remove(solution);
        }
    }

    public void addComment(Comment comment) {
        if (comments == null) {
            comments = new ArrayList<>();
        }
        if (!comments.contains(comment)) {
            comments.add(comment);
        }
    }

    public void removeComment(Comment comment) {
        if (comments != null) {
            comments.remove(comment);
        }
    }

    public void upvote(User user) {
        int status = getVoteStatus(user);
        if (status == 1) {
            return; // already upvoted

        }
        if (status == -1) {
            downvotes--; // switching from downvote

        }
        upvotes++;
        userVotes.put(user, 1);
    }

    @Override
    public void downvote(User user) {
        int status = getVoteStatus(user);
        if (status == -1) {
            return; // already downvoted

                }if (status == 1) {
            upvotes--; // switching from upvote

                }downvotes++;
        userVotes.put(user, -1);
    }

    @Override
    public int getVoteScore() {
        return upvotes - downvotes;
    }

    @Override
    public int getVoteStatus(User user) {
        return userVotes.getOrDefault(user, 0);
    }


    public void markAsDailyQuestion() {
        isDailyQuestion = true;
    }

    public void unmarkAsDailyQuestion() {
        isDailyQuestion = false;
    }

    public boolean contains(String keyword) {
        if (keyword == null) {
            return false;
        }
        String lower = keyword.toLowerCase();
        return (name != null && name.toLowerCase().contains(lower))
                || (description != null && description.toLowerCase().contains(lower));
    }

    public void addImage(String path) {
        imagePath = path;
    }

    public void removeImage(String path) {
        if (imagePath != null && imagePath.equals(path)) {
            imagePath = null;
        }
    }

    @Override
    public String toString() {
        return "Question{name='" + name + "', description='" + description + "', difficulty=" + difficulty
                + ", course=" + course + ", questionType=" + questionType + ", tags=" + tags
                + ", voteScore=" + getVoteScore() + "}";
    }

    // Getters and Setters
    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }

    public ArrayList<String> getTags() {
        return tags;
    }

    public void setTags(ArrayList<String> tags) {
        this.tags = tags;
    }

    public ArrayList<String> getHints() {
        return hints;
    }

    public void setHints(ArrayList<String> hints) {
        this.hints = hints;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public int getGoalTime() {
        return goalTime;
    }

    public void setGoalTime(int goalTime) {
        this.goalTime = goalTime;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public ArrayList<Topic> getTopics() {
        return topics;
    }

    public void setTopics(ArrayList<Topic> topics) {
        this.topics = topics;
    }

    public Contributor getAuthor() {
        return author;
    }

    public void setAuthor(Contributor author) {
        this.author = author;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public ArrayList<Solution> getSolutions() {
        return solutions;
    }

    public void setSolutions(ArrayList<Solution> solutions) {
        this.solutions = solutions;
    }

    public ArrayList<Comment> getComments() {
        return comments;
    }

    public void setComments(ArrayList<Comment> comments) {
        this.comments = comments;
    }

    public int getUpvotes() {
        return upvotes;
    }

    public void setUpvotes(int upvotes) {
        this.upvotes = upvotes;
    }

    public int getDownvotes() {
        return downvotes;
    }

    public void setDownvotes(int downvotes) {
        this.downvotes = downvotes;
    }

    public boolean isDailyQuestion() {
        return isDailyQuestion;
    }

    public void setDailyQuestion(boolean isDailyQuestion) {
        this.isDailyQuestion = isDailyQuestion;
    }

    public Solution getOfficialSolution() {
        return officialSolution;
    }

    public void setOfficialSolution(Solution officialSolution) {
        this.officialSolution = officialSolution;
    }

    public ArrayList<String> getChoices() {
        return choices;
    }

    public void setChoices(ArrayList<String> choices) {
        this.choices = choices;
    }

    public int getCorrectAnswerIndex() {
        return correctAnswerIndex;
    }

    public void setCorrectAnswerIndex(int correctAnswerIndex) {
        this.correctAnswerIndex = correctAnswerIndex;
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    public ArrayList<String> getBlanks() {
        return blanks;
    }

    public void setBlanks(ArrayList<String> blanks) {
        this.blanks = blanks;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public File getPicture() {
        return picture;
    }

    public void setPicture(File picture) {
        this.picture = picture;
    }

    public ArrayList<Section> getSections() {
        return sections;
    }

    public void setSections(ArrayList<Section> sections) {
        this.sections = sections;
    }
}